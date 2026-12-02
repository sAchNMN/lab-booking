@echo off
chcp 936 >nul
setlocal
cd /d "%~dp0"

if not exist node_modules (
    echo [1/2] 首次运行，安装前端依赖 ...
    call npm install
    if errorlevel 1 (
        echo.
        echo [失败] 依赖安装失败，检查网络或 node 版本。
        pause
        exit /b 1
    )
)

echo [2/2] 启动前端 http://localhost:5173
echo        按 Ctrl+C 停止。
echo.
call npm run dev

echo.
echo 前端已退出。
pause
