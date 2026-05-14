@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM 明道云 Agent 开发模式一键启动脚本 (Windows)
REM 同时启动后端 (Spring Boot) 和前端 (Vite dev server)

set PROJECT_ROOT=%~dp0
set FRONTEND_DIR=%PROJECT_ROOT%mingdao-agent-frontend
set BACKEND_PORT=8080
set FRONTEND_PORT=5173

echo ========================================
echo     明道云 Agent 开发环境启动
echo ========================================
echo.

REM 步骤1：检查并安装前端依赖
echo [1/4] 检查前端依赖...
cd /d "%FRONTEND_DIR%"
if not exist "node_modules" (
    echo   首次运行，安装依赖...
    call npm install --silent
) else (
    echo   依赖已安装
)

REM 步骤2：启动后端
echo [2/4] 启动后端服务 (端口 %BACKEND_PORT%)...
cd /d "%PROJECT_ROOT%"
start "MingdaoAgent-Backend" cmd /c "mvn spring-boot:run -pl mingdao-agent-web -q"

REM 等待后端启动
echo   等待后端启动...
set /a count=0
:wait_backend
if !count! geq 30 (
    echo   后端启动超时，请检查日志
    goto :end
)
timeout /t 1 /nobreak >nul
set /a count+=1
curl -s "http://localhost:%BACKEND_PORT%/api/v1/health" >nul 2>&1
if errorlevel 1 goto :wait_backend
echo   后端启动成功

REM 步骤3：启动前端
echo [3/4] 启动前端开发服务器 (端口 %FRONTEND_PORT%)...
cd /d "%FRONTEND_DIR%"
start "MingdaoAgent-Frontend" cmd /c "npm run dev"
timeout /t 3 /nobreak >nul
echo   前端启动成功

REM 步骤4：显示访问信息
echo.
echo [4/4] 服务已启动
echo.
echo ========================================
echo   后端 API:  http://localhost:%BACKEND_PORT%
echo   API 文档:  http://localhost:%BACKEND_PORT%/swagger-ui.html
echo   前端界面:  http://localhost:%FRONTEND_PORT%
echo ========================================
echo.
echo 按任意键停止所有服务...
pause >nul

REM 停止服务
echo 正在停止服务...
taskkill /FI "WINDOWTITLE eq MingdaoAgent-Backend*" /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq MingdaoAgent-Frontend*" /F >nul 2>&1
echo 服务已停止

:end
cd /d "%PROJECT_ROOT%"
