@echo off
setlocal
chcp 65001 >nul
set "JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 %JAVA_TOOL_OPTIONS%"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8 %MAVEN_OPTS%"
set "LANG=zh_CN.UTF-8"


cd /d "%~dp0"
set "ROOT=%~dp0"
set "FRONTEND_DIR=%ROOT%frontend"
set "BACKEND_URL=http://localhost:8088"
set "SWAGGER_URL=http://localhost:8088/swagger-ui/index.html"
set "FRONTEND_URL=http://127.0.0.1:5173"

echo ========================================
echo MES one-click startup
echo ========================================
echo.

if not exist "%ROOT%mvnw.cmd" (
    echo Backend startup file mvnw.cmd was not found.
    pause
    exit /b 1
)

if not exist "%FRONTEND_DIR%\package.json" (
    echo Frontend package.json was not found.
    echo Expected frontend directory:
    echo   %FRONTEND_DIR%
    pause
    exit /b 1
)

where npm.cmd >nul 2>nul
if errorlevel 1 (
    where npm >nul 2>nul
    if errorlevel 1 (
        echo npm was not found. Please install Node.js first.
        pause
        exit /b 1
    )
)

powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 8088 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }" >nul 2>nul
if errorlevel 1 (
    start "MES Backend 8088" cmd /k ""%ROOT%START_BACKEND.bat""
    echo Backend window opened. Waiting before frontend startup...
    timeout /t 5 /nobreak >nul
) else (
    echo Backend port 8088 is already running. Skipping backend startup.
)

powershell -NoProfile -Command "if (Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue) { exit 0 } else { exit 1 }" >nul 2>nul
if errorlevel 1 (
    start "MES Frontend 5173" cmd /k ""%ROOT%START_FRONTEND.bat""
    echo Frontend window opened.
) else (
    echo Frontend port 5173 is already running. Skipping frontend startup.
)

echo Browser opener started. It will open %FRONTEND_URL% after the frontend is ready.
start "MES Browser Opener" powershell -NoProfile -ExecutionPolicy Bypass -File "%ROOT%OPEN_FRONTEND.ps1" -Url "%FRONTEND_URL%" -TimeoutSeconds 120

echo.
echo Backend:  %BACKEND_URL%
echo Swagger:  %SWAGGER_URL%
echo Frontend: %FRONTEND_URL%
echo.
echo Do not close the backend/frontend command windows while using the system.
echo You can close this startup window now.
pause
