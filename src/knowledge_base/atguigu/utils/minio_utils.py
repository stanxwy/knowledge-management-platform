import json

from minio import Minio
from minio.error import S3Error

from atguigu.config.config import minio_config
from atguigu.tool.logger import logger

# minio>=7.2.20 冻结了 S3Error 的实例属性，LangGraph 重试时调用 exc.add_note() 会抛出
# AttributeError: S3Error is frozen，把 NoSuchBucket 之类的真实错误掩盖掉，这里放开 __notes__ 白名单
if hasattr(S3Error, "_EXC_MUTABLES"):
    S3Error._EXC_MUTABLES = {"__traceback__", "__context__", "__cause__", "__notes__"}

# 匿名只读策略：让浏览器能通过 http://endpoint/bucket/object 直接访问图片
BUCKET_POLICY = {
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Principal": {
                "AWS": [
                    "*"
                ]
            },
            "Action": [
                "s3:GetObject"
            ],
            "Resource": [
                f"arn:aws:s3:::{minio_config.bucket_name}/*"
            ]
        }
    ]
}

# 1. 创建MinIO客户端对象（只建连接，不做任何网络请求，避免对启动顺序产生依赖）
minio_client = Minio(
    endpoint=minio_config.endpoint,
    access_key=minio_config.access_key,
    secret_key=minio_config.secret_key,

    # 禁用SSL(https加密传输)
    # secure=True,
    secure=False
)

# 标记Bucket是否已就绪，避免每次获取客户端都多发一次HEAD请求
_bucket_ready = False


def ensure_bucket(force: bool = False) -> None:
    """
    确保Bucket存在，并具备匿名只读权限

    注意：建桶失败不能静默吞掉，否则会得到一个"客户端可用但桶不存在"的半残状态，
    真正报错会推迟到上传时才暴露成 NoSuchBucket

    :param force: True 时强制重新校验，用于MinIO重启/容器重建后桶丢失的自愈
    """
    global _bucket_ready
    if _bucket_ready and not force:
        return

    try:
        if not minio_client.bucket_exists(minio_config.bucket_name):
            # 创建Bucket
            minio_client.make_bucket(minio_config.bucket_name)
            logger.info(f"MinIO Bucket 不存在，已自动创建：{minio_config.bucket_name}")

        # 设置访问权限
        minio_client.set_bucket_policy(minio_config.bucket_name, json.dumps(BUCKET_POLICY))
        _bucket_ready = True
    except Exception as e:
        # 就绪标记保持False，下次调用会再次尝试自愈
        _bucket_ready = False
        logger.error(f"MinIO Bucket 初始化失败：{e}", exc_info=True)
        raise


def get_minio_client() -> Minio:
    """
    获取MinIO客户端，并兜底保证Bucket可用
    :return: MinIO客户端对象
    """
    ensure_bucket()
    return minio_client


if __name__ == '__main__':
    client = get_minio_client()
    logger.info([bucket.name for bucket in client.list_buckets()])
