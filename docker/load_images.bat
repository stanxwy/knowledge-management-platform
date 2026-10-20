@echo off
chcp 65001 >nul
for %%f in (images\*.tar) do (
    echo ===== 导入 %%f =====
    docker load -i "%%f"
)
pause