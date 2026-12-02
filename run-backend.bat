@echo off
chcp 936 >nul
setlocal
cd /d "%~dp0server"

netstat -ano | findstr /R /C:":8080 .*LISTENING" >nul
if not errorlevel 1 (
    echo [提示] 端口 8080 已被占用，后端可能已经在运行。
    echo        先访问 http://localhost:8080/api/ping 确认。
    echo        要重启请先关掉原来的 java 窗口。
    echo.
    pause
    exit /b 1
)

echo [1/2] 编译打包，首次约 20 秒 ...
call mvn package -DskipTests -q
if errorlevel 1 (
    echo.
    echo [失败] 编译没通过，看上面的报错。
    pause
    exit /b 1
)

echo [2/2] 启动后端 http://localhost:8080
echo        按 Ctrl+C 停止。
echo.
java -jar final-javaee\target\lab-booking-server.jar

echo.
echo 后端已退出。
pause
