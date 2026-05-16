@echo off
setlocal enabledelayedexpansion

REM Mingdao Agent Development Mode Startup Script (Windows)
REM Starts both backend (Spring Boot) and frontend (Vite dev server)

set PROJECT_ROOT=%~dp0
set FRONTEND_DIR=%PROJECT_ROOT%mingdao-agent-frontend
set BACKEND_PORT=8080
set FRONTEND_PORT=5173

echo ========================================
echo    Mingdao Agent Development Startup
echo ========================================
echo.

REM Step 1: Check and install frontend dependencies
echo [1/4] Checking frontend dependencies...
cd /d "%FRONTEND_DIR%"
if not exist "node_modules" (
    echo   First run, installing dependencies...
    call npm install --silent
) else (
    echo   Dependencies installed
)

REM Step 2: Start backend
echo [2/4] Starting backend service (port %BACKEND_PORT%)...
cd /d "%PROJECT_ROOT%"
start "MingdaoAgent-Backend" cmd /k "mvn spring-boot:run -pl mingdao-agent-web -q"

REM Wait for backend to start
echo   Waiting for backend to start...
set /a count=0
:wait_backend
if !count! geq 30 (
    echo   Backend startup timeout, please check logs
    goto :end
)
timeout /t 1 /nobreak >nul
set /a count+=1
curl -s "http://localhost:%BACKEND_PORT%/api/v1/health" >nul 2>&1
if errorlevel 1 goto :wait_backend
echo   Backend started successfully

REM Step 3: Start frontend
echo [3/4] Starting frontend dev server (port %FRONTEND_PORT%)...
cd /d "%FRONTEND_DIR%"
start "MingdaoAgent-Frontend" cmd /k "npm run dev"
timeout /t 3 /nobreak >nul
echo   Frontend started successfully

REM Step 4: Display access information
echo.
echo [4/4] Services are running
echo.
echo ========================================
echo   Backend API:  http://localhost:%BACKEND_PORT%
echo   API Docs:     http://localhost:%BACKEND_PORT%/swagger-ui.html
echo   Frontend:     http://localhost:%FRONTEND_PORT%
echo ========================================
echo.
echo Press any key to stop all services...
pause >nul

REM Stop services
echo Stopping services...
taskkill /FI "WINDOWTITLE eq MingdaoAgent-Backend*" /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq MingdaoAgent-Frontend*" /F >nul 2>&1
echo Services stopped

:end
cd /d "%PROJECT_ROOT%"
