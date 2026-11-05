# 1. 创建应用
from datetime import datetime
import uuid
from pathlib import Path
from zoneinfo import ZoneInfo

import uvicorn
from fastapi import FastAPI, HTTPException, BackgroundTasks, Depends
from pydantic import BaseModel, Field
from starlette.middleware.cors import CORSMiddleware
from starlette.responses import FileResponse, StreamingResponse

from atguigu.core.deps import get_reference_answer_service
from atguigu.schema.reference_answer_schema import (
    ReferenceAnswerRequest, ReferenceAnswerResponse, ReferenceAnswerData,
)
from atguigu.services.reference_answer_service import ReferenceAnswerService
from atguigu.query_process.main_graph import KBQueryWorkflow
from atguigu.query_process.state import ANSWER_TYPE_NORMAL
from atguigu.services.query_log_reporter import get_query_log_reporter
from atguigu.utils.mongo_history_utils import get_recent_messages, clear_history
from atguigu.utils.query_metrics_utils import query_metrics_registry
from atguigu.utils.sse_utils_sync import event_generator, create_sse_queue, push_progress
from atguigu.utils.task_utils import update_task_status, TASK_STATUS_PROCESSING, TASK_STATUS_COMPLETED, TASK_STATUS_FAILED
from atguigu.tool.logger import logger
from fastapi import Request
app = FastAPI(
    title="掌柜智库-查询API",
    description="此文档是掌柜智库查询流程的API接口说明"
)

# 2. 跨域
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 允许的源
    allow_credentials=True,  # 允许携带cookie
    allow_methods=["*"],  # 允许的请求方法
    allow_headers=["*"],  # 允许的请求头
)

# 3. 静态页面路由
@app.get("/chat.html")  # 对外访问地址
async def chat():
    # 拼接HTML文件绝对路径
    html_path = Path(__file__).absolute().parent.parent / "page" / "chat.html"
    return FileResponse(html_path)

# 4. 定义接口接收的数据结构
class QueryRequest(BaseModel):
    """查询请求数据结构"""
    query: str = Field(..., description="查询内容")
    session_id: str = Field(None, description="会话ID")
    # 未接入平台时前端不传该字段，默认置 1 保证日志上报可用
    user_id: int = Field(1, gt=0, description="当前平台登录用户ID")


# 5. 后台任务
def run_query_graph(
        session_id: str,
        task_id: str,
        user_query: str,
        user_id: int,
        request_id: str,
        request_start_time: datetime):
    """执行查询图，并在终态后异步上报一次查询日志"""
    final_state = {}
    query_status = 2  # 只是查询是否成功  1 成功  2 失败

    try:
        # 1. 更新任务状态: 处理中
        update_task_status(task_id, TASK_STATUS_PROCESSING)
        push_progress(task_id)

        # 2. 创建本次查询的指标上下文（参数非法时直接抛出，finally 中会清理）
        query_metrics_registry.start(request_id, user_id, request_start_time)

        # 3. 定义初始化状态
        init_state = {
            "original_query": user_query,
            "session_id": session_id,
            "task_id": task_id,
            "user_id": user_id,
            "request_id": request_id,
            "request_start_time": request_start_time,
        }

        # 4. 启动工作流(调用 stream)，逐节点合并出终态
        for chunk in KBQueryWorkflow.create_and_run(init_state, stream=True):
            for node_name, node_result in (chunk or {}).items():
                # logger.info(f"{node_name}: {node_result}")
                logger.info(f"{node_name}")
                if isinstance(node_result, dict):
                    final_state.update(node_result)

        # 5. 更新任务状态: 完成
        update_task_status(task_id, TASK_STATUS_COMPLETED)
        push_progress(task_id)
        query_status = 1

    except Exception as e:
        # 6. 更新任务状态:失败（失败同样要上报）
        update_task_status(task_id, TASK_STATUS_FAILED)
        push_progress(task_id)
        logger.error(f"流程执行异常: {e}")

    finally:
        # 7. FINAL 已由 node_answer_output 推送给前端，这里上报不阻塞用户响应
        try:
            log_request = query_metrics_registry.finish(
                request_id,
                query_status,
                final_state.get("item_names") or [],
                int(final_state.get("answer_type", ANSWER_TYPE_NORMAL)),
                rewirtten_query=final_state.get("rewritten_query") or "",
            )
            get_query_log_reporter().report_async(log_request)
        except Exception as exc:
            query_metrics_registry.discard(request_id)
            logger.error(
                f"查询日志快照构造或异步上报启动失败: "
                f"requestId={request_id} errorType={type(exc).__name__}"
            )

# 6. RAG查询
@app.post("/query")
async def query(
        background_tasks: BackgroundTasks,
        request: QueryRequest):

    # 1. 获取用户问题
    user_query = request.query

    # 2. 获取session_id,如果没有则创建一个
    session_id = request.session_id

    # 3. 生成任务id与查询日志标识
    task_id = str(uuid.uuid4())
    request_id = task_id
    request_start_time = datetime.now(ZoneInfo("Asia/Shanghai"))

    # 4. 创建一个异步队列
    create_sse_queue(task_id)

    # 5. 启动后台任务
    background_tasks.add_task(
        run_query_graph,
        session_id,
        task_id,
        user_query,
        request.user_id,
        request_id,
        request_start_time,
    )



    # 6. 返回结果
    return {
        "message": "查询请求已经提交，结果正在处理中...",
        "session_id": session_id,
        "task_id": task_id,
        "request_id": request_id
    }

# 7. sse 实时返回结果
@app.get("/stream/{task_id}")
async def stream(task_id: str, request: Request):

    return StreamingResponse(
        event_generator(task_id, request),
        media_type="text/event-stream",
        headers={
            "Cache-Control": "no-cache",
            "Connection": "keep-alive",
            "X-Accel-Buffering": "no"
        }
    )

# 8. 清空指定会话的历史记录
@app.delete("/history/{session_id}")
async def clear_chat_history(session_id: str):
    count = clear_history(session_id)
    return {"message": "历史会话已清空", "deleted_count": count}

# 9. 查询指定会话的历史记录
@app.get("/history/{session_id}")
async def history(session_id: str, limit: int = 50):
    try:
        records = reversed(get_recent_messages(session_id, limit=limit))
        items = [{
            "_id": str(r.get("_id")) if r.get("_id") is not None else "",
            "session_id": r.get("session_id", ""),
            "role": r.get("role", ""),
            "text": r.get("text", ""),
            "rewritten_query": r.get("rewritten_query", ""),
            "item_names": r.get("item_names", []),
            "ts": r.get("ts")
        } for r in records]

        return {"session_id": session_id, "items": items}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"history error: {e}")

# 10. 健康检查
@app.get("/health")
async def health():
    return {"ok": True}

# 11. 生成问题簇参考答案（供 Java 平台调用，复用查询工作流，不落库）
@app.post(
    "/internal/question-clusters/reference-answer",
    summary="生成问题簇参考答案",
    description="复用知识库查询工作流，为问题簇的标准问题生成参考答案（仅回填页面，不落库）",
    response_model=ReferenceAnswerResponse,
)
def generate_reference_answer(
        request: ReferenceAnswerRequest,
        service: ReferenceAnswerService = Depends(get_reference_answer_service),
):
    """根据标准问题走 LangGraph 工作流生成参考答案。"""
    try:
        answer = service.generate(request)
        return ReferenceAnswerResponse(
            code=0,
            message="success",
            data=ReferenceAnswerData(referenceAnswer=answer),
        )
    except Exception as exc:
        logger.exception(f"生成参考答案失败: {exc}")
        return ReferenceAnswerResponse(
            code=500,
            message="生成参考答案失败",
            data=ReferenceAnswerData(referenceAnswer=""),
        )

if __name__ == "__main__":
    uvicorn.run(app, host="127.0.0.1", port=8001)