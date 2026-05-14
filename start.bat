@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM 明道云 Agent 生产模式启动脚本 (Windows)
REM 自动构建并启动应用

set PROJECT_ROOT=%~dp0
set JAR_NAME=mingdao-agent-web-1.0.0-SNAPSHOT.jar
set JAR_PATH=%PROJECT_ROOT%mingdao-agent-web\target\%JAR_NAME%
set FRONTEND_DIR=%PROJECT_ROOT%mingdao-agent-frontend
set FRONTEND_DIST=%FRONTEND_DIR%\dist
set FRONTEND_TARGET=%PROJECT_ROOT%mingdao-agent-web\src\main\resources\static

echo ========================================
echo     明道云 Agent 生产模式启动
echo ========================================
echo.

REM 步骤1：构建前端
if not exist "%FRONTEND_DIST%" (
    echo [1/3] 构建前端...
    cd /d "%FRONTEND_DIR%"
    call npm install --silent
    call npm run build
    cd /d "%PROJECT_ROOT%"
) else (
    echo [1/3] 前端 dist/ 已是最新
)

REM 步骤2：复制前端到后端静态资源目录
echo [2/3] 复制前端到后端静态资源...
if exist "%FRONTEND_TARGET%" rmdir /s /q "%FRONTEND_TARGET%"
xcopy /E /I /Q "%FRONTEND_DIST%" "%FRONTEND_TARGET%" >nul

REM 步骤3：Maven 构建并启动
echo [3/3] 构建并启动应用...
cd /d "%PROJECT_ROOT%"

REM 如果 JAR 不存在，重新构建
if not exist "%JAR_PATH%" (
    echo   重新构建后端...
    call mvn clean package -DskipTests -q
)

echo.
echo 启动应用...
java -jar "%JAR_PATH%" --server.port=8080 %*

cd /d "%PROJECT_ROOT%"
