@echo off
setlocal

cd /d "%~dp0"

echo ========================================
echo MES Backend startup - port 8088
echo ========================================
echo.

if not exist "%~dp0mvnw.cmd" (
    echo Backend startup file mvnw.cmd was not found.
    echo Current directory: %~dp0
    pause
    exit /b 1
)

call "%~dp0mvnw.cmd" spring-boot:run

echo.
echo Backend process ended. If this is unexpected, copy the error above.
pause
