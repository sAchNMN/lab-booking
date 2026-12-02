@echo off
chcp 936 >nul
setlocal

set "MYSQL_BIN=C:/Program Files\MySQL\MySQL Server 26.10\bin"

echo 正在停止 MySQL ...
"%MYSQL_BIN%\mysqladmin.exe" -uroot -p123456 shutdown
if errorlevel 1 (
    echo [失败] 停止失败，可能本来就没在运行。
) else (
    echo 已停止。
)
pause
