# atguigu/query_process/state.py

from datetime import datetime
from typing import TypedDict, List

ANSWER_TYPE_NORMAL = 0
ANSWER_TYPE_MISSING = 1
ANSWER_TYPE_FORBIDDEN = 2
ANSWER_TYPE_CLARIFY = 3

class QueryGraphState(TypedDict):
    """
    查询流程图状态
    包含整个查询流程中传递的所有数据。
    """

    task_id: str # 任务ID
    session_id: str  # 会话ID
    message_id: str  # 消息ID

    # 查询日志上报相关（缺少时按默认值处理，不参与业务判断）
    user_id: int  # 当前平台登录用户ID
    request_id: str  # 查询全链路幂等ID，与 task_id 相同
    request_start_time: datetime  # 带时区的查询开始时间
    first_token_time: datetime  # 首次产生用户可见答案的时间

    original_query: str  # 用户原始问题

    # 检索过程中的中间数据
    embedding_chunks: list  # 普通向量检索回来的切片
    hyde_embedding_chunks: list  # 已向量化的假设性问题切片
    web_search_docs: list  # 网络搜索回来的文档

    # 排序过程中的数据
    rrf_chunks: list  # RRF 融合排序后的切片
    reranked_docs: list  # 重排序后的最终 Top-K 文档

    # 生成过程中的数据
    prompt: str  # 组装好的 Prompt
    answer: str  # 最终生成的答案
    answer_type: int # 回答类型：0正常、1资料缺失、2权限拒答、3澄清追问
    # 辅助信息
    item_names: List[str]  # 提取出的商品名称
    rewritten_query: str  # 改写后的问题
    history: list  # 历史对话记录
    is_stream: bool  # 是否流式输出