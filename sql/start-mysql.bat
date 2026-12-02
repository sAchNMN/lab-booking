@echo off
chcp 936 >nul
setlocal

rem ===== 改这两行即可迁移到别的机器 =====
set "MYSQL_BIN=C:/Program Files\MySQL\MySQL Server 26.10\bin"
set "MYSQL_LOCAL=C:/Users/34759/mysql-local"
rem =====================================

set "MYINI=%MYSQL_LOCAL%\my.ini"

if not exist "%MYINI%" (
    echo [错误] 找不到配置文件：%MYINI%
    echo        先按 README 建本地实例，或改本文件顶部的 MYSQL_LOCAL。
    pause
    exit /b 1
)

netstat -ano | findstr /R /C:":3306 .*LISTENING" >nul
if not errorlevel 1 (
    echo [提示] 3306 已在监听，数据库可能已经在运行。
    echo        需要重启的话，先运行 stop-mysql.bat。
    pause
    exit /b 1
)

echo 启动 MySQL 127.0.0.1:3306
echo 关闭本窗口即停止数据库。
echo.
"%MYSQL_BIN%\mysqld.exe" --defaults-file="%MYINI%" --console

echo.
echo MySQL 已退出。
pause
