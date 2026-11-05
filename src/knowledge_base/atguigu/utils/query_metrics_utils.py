# atguigu/utils/query_metrics_utils.py
"""
查询指标采集：按 requestId 累计 Token、记录首 Token 时间，并生成终态上报快照。

线程安全，兼容 LangGraph 并行节点的并发累加。
"""

import threading
from dataclasses import dataclass, field
from datetime import datetime
from typing import Any, Dict, List, Optional, Tuple

from atguigu.schema.query_log_schema import KnowledgeQueryLogRequest
from atguigu.tool.logger import logger


def _value(source: Any, name: str) -> Any:
    """兼容字典和对象两种 usage 元数据结构"""
    if source is None:
        return None
    if isinstance(source, dict):
        return source.get(name)
    return getattr(source, name, None)


def _non_negative_int(value: Any) -> Optional[int]:
    """把有效 Token 数转换为非负整数"""
    if isinstance(value, bool) or value is None:
        return None
    try:
        parsed = int(value)
    except (TypeError, ValueError):
        return None
    return parsed if parsed >= 0 else None


def _first_token_value(sources: List[Any], names: List[str]) -> Optional[int]:
    """按候选元数据和字段名顺序读取第一个有效 Token 数"""
    for source in sources:
        for name in names:
            token_value = _non_negative_int(_value(source, name))
            if token_value is not None:
                return token_value
    return None


def extract_token_usage(response: Any) -> Tuple[Optional[int], Optional[int]]:
    """
    从 LangChain 消息或供应商响应元数据读取 Token usage

    依次兼容：usage_metadata -> response_metadata.token_usage
    -> response_metadata.usage -> 对象 usage 属性 -> response_metadata 本身
    """
    usage = _value(response, "usage_metadata")
    response_metadata = _value(response, "response_metadata")
    token_usage = _value(response_metadata, "token_usage")
    response_usage = _value(response_metadata, "usage")
    direct_usage = _value(response, "usage")
    sources = [usage, token_usage, response_usage, direct_usage, response_metadata]
    input_tokens = _first_token_value(
        sources,
        ["input_tokens", "prompt_tokens", "input_token_count", "prompt_token_count"],
    )
    output_tokens = _first_token_value(
        sources,
        ["output_tokens", "completion_tokens", "output_token_count", "completion_token_count"],
    )
    return input_tokens, output_tokens


@dataclass
class QueryMetricsAccumulator:
    """单次查询的指标累加器"""

    request_id: str
    user_id: int
    request_start_time: datetime
    first_token_time: Optional[datetime] = None
    input_token_count: int = 0
    output_token_count: int = 0
    llm_call_count: int = 0
    input_usage_unknown: bool = False
    output_usage_unknown: bool = False
    lock: threading.Lock = field(default_factory=threading.Lock, repr=False)


class QueryMetricsRegistry:
    """以 requestId 隔离查询指标，支持并行节点累计"""

    def __init__(self) -> None:
        """初始化查询指标容器和注册表锁"""
        self._items: Dict[str, QueryMetricsAccumulator] = {}
        self._lock = threading.Lock()

    def start(self, request_id: str, user_id: int, request_start_time: datetime) -> None:
        """在查询开始时创建指标上下文"""
        if not request_id or request_start_time.tzinfo is None:
            raise ValueError("request_id 和带时区的 request_start_time 均为必填")
        accumulator = QueryMetricsAccumulator(request_id, user_id, request_start_time)
        with self._lock:
            self._items[request_id] = accumulator

    def record_usage(self, request_id: str, response: Any, node_name: str = "") -> None:
        """累计一次 LLM 调用返回的输入和输出 Token"""
        accumulator = self._get(request_id)
        if accumulator is None:
            return
        input_tokens, output_tokens = extract_token_usage(response)
        with accumulator.lock:
            accumulator.llm_call_count += 1
            if input_tokens is None:
                accumulator.input_usage_unknown = True
            else:
                accumulator.input_token_count += input_tokens
            if output_tokens is None:
                accumulator.output_usage_unknown = True
            else:
                accumulator.output_token_count += output_tokens
        if input_tokens is None or output_tokens is None:
            logger.warning(
                f"LLM usage 缺失: requestId={request_id} node={node_name} "
                f"responseType={type(response).__name__ if response is not None else 'None'}"
            )

    def mark_first_token(self, request_id: str, occurred_at: datetime) -> None:
        """只记录当前查询第一次产生答案的时间"""
        accumulator = self._get(request_id)
        if accumulator is None:
            return
        with accumulator.lock:
            if accumulator.first_token_time is not None:
                return
            if occurred_at.tzinfo is None or occurred_at < accumulator.request_start_time:
                logger.warning(f"首 Token 时间无效: requestId={request_id}")
                return
            accumulator.first_token_time = occurred_at

    def finish(
        self,
        request_id: str,
        query_status: int,
        item_names: List[str],
        answer_type: int,
        rewirtten_query: str = "",
    ) -> KnowledgeQueryLogRequest:
        """
        移除指标上下文并生成待上报的终态日志

        Token 语义：
        1. 一次 LLM 都没调用 -> 0 / 0
        2. 有调用但任一调用缺 usage -> null / null（该方向视为“未知”）
        3. 所有调用 usage 完整 -> 实际累计值
        """
        with self._lock:
            accumulator = self._items.pop(request_id, None)
        if accumulator is None:
            raise KeyError(f"查询指标上下文不存在: {request_id}")
        with accumulator.lock:
            no_llm_calls = accumulator.llm_call_count == 0
            input_count = (
                0 if no_llm_calls else
                None if accumulator.input_usage_unknown else accumulator.input_token_count
            )
            output_count = (
                0 if no_llm_calls else
                None if accumulator.output_usage_unknown else accumulator.output_token_count
            )
            logger.info(
                f"查询 Token 汇总完成: requestId={request_id} llmCallCount={accumulator.llm_call_count} "
                f"inputTokenCount={input_count} outputTokenCount={output_count} "
                f"inputUsageUnknown={accumulator.input_usage_unknown} "
                f"outputUsageUnknown={accumulator.output_usage_unknown}"
            )
            return KnowledgeQueryLogRequest(
                request_id=accumulator.request_id,
                rewirtten_query=rewirtten_query,
                user_id=accumulator.user_id,
                request_start_time=accumulator.request_start_time,
                first_token_time=accumulator.first_token_time,
                input_token_count=input_count,
                output_token_count=output_count,
                item_names=list(dict.fromkeys(item_names or [])),
                query_status=query_status,
                answer_type=answer_type,
            )

    def discard(self, request_id: str) -> None:
        """快照构造或线程启动失败时移除残留上下文"""
        with self._lock:
            self._items.pop(request_id, None)

    def _get(self, request_id: str) -> Optional[QueryMetricsAccumulator]:
        """按 requestId 获取当前查询指标上下文"""
        with self._lock:
            return self._items.get(request_id)


# 进程内单例
query_metrics_registry = QueryMetricsRegistry()
