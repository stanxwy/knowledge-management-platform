# atguigu/schema/query_log_schema.py
"""
查询日志上报 Schema 定义

字段与知识管理平台 POST /openapi/kmp/knowledgeQueryLog 的报文契约一一对应：
Python 侧使用下划线命名，输出时按驼峰别名序列化。
"""

from datetime import datetime
from typing import List, Literal, Optional

from pydantic import BaseModel, ConfigDict, Field


class _CamelCaseModel(BaseModel):
    """允许使用 Python 字段名构造，按驼峰别名输出"""

    model_config = ConfigDict(populate_by_name=True)


class KnowledgeQueryLogRequest(_CamelCaseModel):
    """发送给知识管理平台的查询日志"""

    request_id: str = Field(..., alias="requestId")
    # 注意：rewirttenQuery 是平台既有拼写契约，不要单方面改成 rewrittenQuery
    rewirtten_query: str = Field("", alias="rewirttenQuery", description="当次查询使用的改写问题")
    user_id: int = Field(..., gt=0, alias="userId")
    request_start_time: datetime = Field(..., alias="requestStartTime")
    first_token_time: Optional[datetime] = Field(None, alias="firstTokenTime")
    input_token_count: Optional[int] = Field(None, ge=0, alias="inputTokenCount")
    output_token_count: Optional[int] = Field(None, ge=0, alias="outputTokenCount")
    item_names: List[str] = Field(default_factory=list, alias="itemNames")
    query_status: Literal[1, 2] = Field(..., alias="queryStatus")
    answer_type: Literal[0, 1, 2, 3] = Field(..., alias="answerType")
