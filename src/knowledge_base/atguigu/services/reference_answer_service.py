"""参考答案服务：复用现有 LangGraph 查询工作流生成答案。"""

import uuid
from datetime import datetime
from zoneinfo import ZoneInfo

from atguigu.query_process.main_graph import KBQueryWorkflow
from atguigu.schema.reference_answer_schema import ReferenceAnswerRequest
from atguigu.tool.logger import logger


class ReferenceAnswerService:
    """调用 KBQueryWorkflow 同步生成问题簇的标准答案。"""

    def generate(self, request: ReferenceAnswerRequest) -> str:
        """依据标准问题走查询工作流生成参考答案，仅返回文本、不落库。"""
        standard_question = (request.standard_question or "").strip()
        if not standard_question:
            return ""

        request_id = request.request_id or str(uuid.uuid4())

        init_state = {
            "original_query": standard_question,
            "task_id": request_id,
            "request_id": request_id,
            # 一次性会话，避免污染真实 FAQ 会话历史
            "session_id": f"reference-answer-{request_id}",
            "user_id": 1,
            "request_start_time": datetime.now(ZoneInfo("Asia/Shanghai")),
            "is_stream": False,
        }

        # 未创建 SSE 队列、未注册指标上下文，工作流内的推送与埋点均为安全空操作。
        final_state = KBQueryWorkflow.create_and_run(init_state, stream=False) or {}

        answer = final_state.get("answer") or ""
        logger.info(
            "参考答案生成完成: requestId=%s answerType=%s hasAnswer=%s",
            request_id,
            final_state.get("answer_type"),
            bool(answer),
        )
        return answer
