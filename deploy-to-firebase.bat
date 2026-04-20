@echo off
SETLOCAL EnableDelayedExpansion

echo ==========================================
echo Collaborative Task Manager Deployer
echo ==========================================

:: 1. Check for Firebase CLI
where firebase >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Firebase CLI not found. 
    echo Please install it from: https://firebase.google.com/docs/cli#install_the_firebase_cli
    pause
    exit /b 1
)

:: 2. Check for GCloud CLI
where gcloud >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Google Cloud SDK (gcloud) not found.
    echo This is required to host the Spring Boot backend on Cloud Run.
    echo Please install it from: https://cloud.google.com/sdk/docs/install
    pause
    exit /b 1
)

:: 3. Set Project ID
SET PROJECT_ID=collaborative-task-manag-35059
echo Using Project: !PROJECT_ID!

:: 4. Build Frontend
echo.
echo [1/4] Building React Frontend...
cd /d "%~dp0task-manager-frontend"
call npm install
call npm run build
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Frontend build failed.
    pause
    exit /b 1
)

:: 5. Deploy Backend to Cloud Run
echo.
echo [2/4] Building and Deploying Backend to Cloud Run...
cd /d "%~dp0task-manager-backend"
:: We use gcloud builds submit to build the docker image on Google's servers
:: This means you don't even need Docker installed locally!
call gcloud builds submit --tag gcr.io/!PROJECT_ID!/task-manager-api --project !PROJECT_ID!
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Backend build/push failed.
    pause
    exit /b 1
)

echo.
echo [3/4] Deploying to Cloud Run...
call gcloud run deploy task-manager-api ^
  --image gcr.io/!PROJECT_ID!/task-manager-api ^
  --platform managed ^
  --region us-central1 ^
  --allow-unauthenticated ^
  --project !PROJECT_ID!
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Cloud Run deployment failed.
    pause
    exit /b 1
)

:: 6. Deploy Frontend to Firebase Hosting
echo.
echo [4/4] Deploying Frontend to Firebase Hosting...
cd /d "%~dp0task-manager-frontend"
call firebase deploy --only hosting --project !PROJECT_ID!
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Firebase Hosting deployment failed.
    pause
    exit /b 1
)

echo.
echo ==========================================
echo DEPLOYMENT COMPLETE!
echo Your project should now be live at:
echo https://!PROJECT_ID!.web.app
echo ==========================================
pause
