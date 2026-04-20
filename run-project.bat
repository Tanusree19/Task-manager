@echo off
TITLE Collaborative Task Manager Runner
SETLOCAL EnableDelayedExpansion

:: Get the directory where this script is located
SET "BASE_DIR=%~dp0"
cd /d "!BASE_DIR!"

echo ==========================================
echo Starting Collaborative Task Manager...
echo Base Directory: !BASE_DIR!
echo ==========================================

:: Check for Backend folder
if not exist "task-manager-backend" (
    echo [ERROR] Backend folder 'task-manager-backend' not found in !BASE_DIR!
    pause
    exit /b
)

:: Check for Frontend folder
if not exist "task-manager-frontend" (
    echo [ERROR] Frontend folder 'task-manager-frontend' not found in !BASE_DIR!
    pause
    exit /b
)

:: Start Backend in a new window
echo Starting Spring Boot Backend...
:: Using cmd /k to see errors and keep the window open
start "Backend (Port 8080)" cmd /k "cd /d "!BASE_DIR!task-manager-backend" && .\mvnw.cmd spring-boot:run"

:: Start Frontend in a new window
echo Starting React Frontend...
start "Frontend (Port 5173)" cmd /k "cd /d "!BASE_DIR!task-manager-frontend" && (if not exist node_modules (echo Installing dependencies... && npm install)) && npm run dev"

echo.
echo ==========================================
echo Launching... Check the new terminal windows.
echo.
echo [Backend]  : http://localhost:8080
echo [Frontend] : http://localhost:5173
echo.
echo NOTE: If windows close, ensure Java 17+ and 
echo Node.js 18+ are in your PATH.
echo ==========================================
pause
