import base64
from pathlib import Path

from langchain_openai import ChatOpenAI

from atguigu.config.config import lm_config
from atguigu.tool.logger import logger


def main(image_path: str):
    logger.info(f"base_url={lm_config.base_url}")
    logger.info(f"vl_model={lm_config.vl_model}")
    logger.info(f"api_key={'已配置' if lm_config.api_key else '缺失'}")

    suffix = Path(image_path).suffix.lower().lstrip(".")
    mime_type = {
        "jpg": "image/jpeg", "jpeg": "image/jpeg", "png": "image/png",
        "gif": "image/gif", "webp": "image/webp", "bmp": "image/bmp",
    }.get(suffix, "image/jpeg")

    image_data = Path(image_path).read_bytes()
    logger.info(f"图片大小：{len(image_data) / 1024 / 1024:.2f}MB，MIME：{mime_type}")

    model = ChatOpenAI(
        model=lm_config.vl_model,
        api_key=lm_config.api_key,
        base_url=lm_config.base_url,
        temperature=lm_config.llm_temperature,
        timeout=60,
        max_retries=1,
    )

    messages = [{
        "role": "user",
        "content": [
            {"type": "text", "text": "请用一句话描述这张图片的内容。"},
            {"type": "image_url", "image_url": {
                "url": f"data:{mime_type};base64,{base64.b64encode(image_data).decode('utf-8')}"
            }},
        ],
    }]

    try:
        response = model.invoke(messages)
        logger.info(f"模型返回：{response.content}")
    except Exception as e:
        logger.exception(f"调用失败：{e}")


if __name__ == "__main__":
    main(r"D:\doc\20261018\f27b9f28-e78c-4312-aa86-8afa5888e873\万用表RS-12的使用\images\17a896b47789994e2944e1590940a56fff9a93c68fed9b924cd572f4917cf087.jpg")