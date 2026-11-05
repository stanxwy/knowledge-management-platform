# atguigu/services/query_log_reporter.py
"""
查询日志异步上报

使用独立守护线程调用一次平台接口，失败只打日志，不重试、不抛出，
保证日志上报永远不会影响查询结果返回（fail-open）。
"""

import threading

import httpx

from atguigu.config.config import query_log_config
from atguigu.schema.query_log_schema import KnowledgeQueryLogRequest
from atguigu.tool.logger import logger


class QueryLogReporter:
    """使用独立守护线程执行一次日志接口调用"""

    def report_async(self, log_request: KnowledgeQueryLogRequest) -> None:
        """启动后台线程发送日志，不阻塞查询结果返回"""
        if not query_log_config.enabled:
            logger.info(f"查询日志上报已关闭，跳过: requestId={log_request.request_id}")
            return
        threading.Thread(
            target=self._send,
            args=(log_request,),
            name=f"query-log-{log_request.request_id}",
            daemon=True,
        ).start()

    def _send(self, log_request: KnowledgeQueryLogRequest) -> None:
        """调用一次平台日志接口，失败时仅记录错误日志"""
        try:
            payload = log_request.model_dump(by_alias=True, mode="json")
            logger.info(
                f"查询日志开始上报: url={query_log_config.url} "
                f"requestId={log_request.request_id} queryStatus={log_request.query_status} "
                f"answerType={log_request.answer_type}"
            )
            response = httpx.post(
                query_log_config.url,
                json=payload,
                timeout=query_log_config.timeout_seconds,
            )
            response.raise_for_status()
            logger.info(
                f"查询日志上报成功: requestId={log_request.request_id} "
                f"queryStatus={log_request.query_status} answerType={log_request.answer_type} "
                f"status={response.status_code}"
            )
        except Exception as exception:
            status_code = getattr(getattr(exception, "response", None), "status_code", None)
            logger.error(
                f"查询日志上报失败: requestId={log_request.request_id} "
                f"answerType={log_request.answer_type} status={status_code} "
                f"errorType={type(exception).__name__}"
            )


_reporter = QueryLogReporter()


def get_query_log_reporter() -> QueryLogReporter:
    """返回进程内共享的查询日志上报器"""
    return _reporter
