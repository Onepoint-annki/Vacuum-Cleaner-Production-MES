@echo off
setlocal
chcp 65001 >nul
set "JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 %JAVA_TOOL_OPTIONS%"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8 %MAVEN_OPTS%"
set "LANG=zh_CN.UTF-8"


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
