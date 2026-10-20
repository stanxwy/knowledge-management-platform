from datetime import datetime
from urllib.parse import quote

minio_object_name = f"origin_files/{datetime.now().strftime('%Y%m%d')}/文件123abc.pdf"
encoded_object_name = quote(minio_object_name)

print(minio_object_name)
print(encoded_object_name)