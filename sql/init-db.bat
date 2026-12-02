@echo off
title Import lab_booking database
set "MYSQL=C:\Program Files\MySQL\MySQL Server 26.10\bin\mysql.exe"

if not exist "%MYSQL%" (
    echo [FAILED] mysql.exe not found:
    echo          %MYSQL%
    pause
    exit /b 1
)

echo Importing schema.sql into lab_booking ...
"%MYSQL%" -uroot -p123456 --default-character-set=utf8mb4 < "%~dp0schema.sql"

if errorlevel 1 (
    echo.
    echo [FAILED] Import error.
    echo          Most likely MySQL is not running.
    echo          Run start-mysql.bat first, then retry.
) else (
    echo.
    echo [OK] Database lab_booking is ready.
    echo      Accounts: admin / 123456   student / 123456
)
pause
