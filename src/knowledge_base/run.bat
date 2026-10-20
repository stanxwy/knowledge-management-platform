@echo off
start "import_server :8000" cmd /k uv run uvicorn atguigu.web.api.import_router:app --host 0.0.0.0 --port 8000 --reload
start "query_server  :8001" cmd /k uv run uvicorn atguigu.web.api.query_router:app --host 0.0.0.0 --port 8001 --reload