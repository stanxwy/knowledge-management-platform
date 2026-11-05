"""参考答案接口契约模型：兼容 Java 侧驼峰入参与统一响应包装。"""

from pydantic import BaseModel, ConfigDict, Field


class ReferenceAnswerRequest(BaseModel):
    """Java knowledgeSystemRestClient 发来的参考答案请求（字段为驼峰）。"""

    model_config = ConfigDict(populate_by_name=True)

    request_id: str = Field(default="", alias="requestId", description="全链路幂等ID")
    question_cluster_id: int | None = Field(default=None, alias="questionClusterId", description="问题簇ID")
    standard_question: str = Field(..., alias="standardQuestion", description="标准问题")
    document_id: str = Field(default="", alias="documentId", description="知识单元文档ID")


class ReferenceAnswerData(BaseModel):
    """响应数据体，对外字段名为 referenceAnswer。"""

    model_config = ConfigDict(populate_by_name=True)

    reference_answer: str = Field(default="", alias="referenceAnswer", description="生成的参考答案")


class ReferenceAnswerResponse(BaseModel):
    """外部服务统一响应，匹配 Java ExternalResponse{code,message,data}。"""

    code: int = Field(default=0, description="0 表示成功")
    message: str = Field(default="success", description="提示信息")
    data: ReferenceAnswerData = Field(default_factory=ReferenceAnswerData)
