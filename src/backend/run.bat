@echo off
setlocal
cd /d "%~dp0"

rem ============================================================
rem  One-click launcher for ruoyi-admin  (test only)
rem
rem  usage:
rem    run.bat               build if needed, run on port 8080
rem    run.bat 8081          run on port 8081
rem    run.bat 8080 rebuild  force a clean rebuild before running
rem ============================================================

set "MVN=D:\dev\apache-maven-3.9.16\bin\mvn.cmd"
for /f "delims=" %%m in ('where mvn.cmd 2^>nul') do set "MVN=%%m"

set "JAR=ruoyi-admin\target\ruoyi-admin.jar"
set "PORT=8080"

set "GOAL=package"
if not "%~1"=="" set "PORT=%~1"
if /i "%~2"=="rebuild" set "GOAL=clean package"
if /i "%~2"=="rebuild" del /q "%JAR%" 2>nul

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

if exist "%JAR%" goto run

echo [1/2] building ruoyi-admin, first run takes a few minutes ...
call "%MVN%" -DskipTests %GOAL% -pl ruoyi-admin -am
if errorlevel 1 goto fail

:run
echo [2/2] starting ruoyi-admin on port %PORT%
echo       http://localhost:%PORT%
java -jar "%JAR%" --server.port=%PORT%
echo.
echo ruoyi-admin exited, code=%errorlevel%
pause
goto :eof

:fail
echo.
echo BUILD FAILED - see the maven output above
pause
exit /b 1
