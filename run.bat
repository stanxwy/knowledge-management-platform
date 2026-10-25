@echo off

cd docker
call docker compose up -d

cd ..\src\frontend
start "frontend 80" cmd /k npm run dev

cd ..\knowledge_base
call run.bat

cd ..\backend
call run.bat 8080 rebuild