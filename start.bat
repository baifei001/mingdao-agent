@echo off
setlocal enabledelayedexpansion

REM Mingdao Agent Production Mode Startup Script (Windows)
REM Builds and starts the application

set PROJECT_ROOT=%~dp0
set JAR_NAME=mingdao-agent-web-1.0.0-SNAPSHOT.jar
set JAR_PATH=%PROJECT_ROOT%mingdao-agent-web\target\%JAR_NAME%
set FRONTEND_DIR=%PROJECT_ROOT%mingdao-agent-frontend
set FRONTEND_DIST=%FRONTEND_DIR%\dist
set FRONTEND_TARGET=%PROJECT_ROOT%mingdao-agent-web\src\main\resources\static

echo ========================================
echo    Mingdao Agent Production Startup
echo ========================================
echo.

REM Step 1: Build frontend
if not exist "%FRONTEND_DIST%" (
    echo [1/3] Building frontend...
    cd /d "%FRONTEND_DIR%"
    call npm install --silent
    call npm run build
    cd /d "%PROJECT_ROOT%"
) else (
    echo [1/3] Frontend dist/ is up to date
)

REM Step 2: Copy frontend to backend static resources
echo [2/3] Copying frontend to backend static resources...
if exist "%FRONTEND_TARGET%" rmdir /s /q "%FRONTEND_TARGET%"
xcopy /E /I /Q "%FRONTEND_DIST%" "%FRONTEND_TARGET%" >nul

REM Step 3: Maven build and start
echo [3/3] Building and starting application...
cd /d "%PROJECT_ROOT%"

REM Rebuild if JAR doesn't exist
if not exist "%JAR_PATH%" (
    echo   Rebuilding backend...
    call mvn clean package -DskipTests -q
)

echo.
echo Starting application...
java -jar "%JAR_PATH%" --server.port=8080 %*

cd /d "%PROJECT_ROOT%"
