@echo off
setlocal
chcp 65001 >nul
set "JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 %JAVA_TOOL_OPTIONS%"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8 %MAVEN_OPTS%"
set "LANG=zh_CN.UTF-8"


cd /d "%~dp0frontend"

echo ========================================
echo MES Frontend startup - port 5173
echo ========================================
echo.

if not exist "package.json" (
    echo Frontend package.json was not found.
    echo Expected directory: %~dp0frontend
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
    set "NPM=npm"
) else (
    set "NPM=npm.cmd"
)

if not exist "node_modules" (
    echo node_modules was not found. Installing frontend dependencies...
    call %NPM% install
    if errorlevel 1 (
        echo.
        echo npm install failed. Please copy the error above.
        pause
        exit /b 1
    )
) else (
    echo node_modules already exists. Skipping npm install.
)

echo.
echo Starting frontend dev server...
call %NPM% run dev

echo.
echo Frontend process ended. If this is unexpected, copy the error above.
pause
