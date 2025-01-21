@echo off
setlocal enabledelayedexpansion
REM 使用方式 打开cmd输入: kill_port 端口号
REM 检查是否提供了端口号作为参数
if "%~1"=="" (
    echo 请提供要杀死的端口号作为参数。
    exit /b 1
)

set PORT=%1

REM 使用 netstat 找到占用指定端口的进程ID
for /f "tokens=5" %%i in ('netstat -ano ^| findstr /i /c:":%PORT% "') do (
    set PID=%%i
    REM 去掉 PID 末尾的空格（如果有）
    REM set PID=!PID:~0,-1!
    REM 调用 taskkill 杀死进程
    taskkill /F /PID !PID!
    echo 已杀死端口 %PORT% 上的进程，进程ID为 !PID!。
    goto :end
)

REM 如果没有找到占用端口的进程，给出提示
:end
if not defined PID (
    echo 未找到占用端口 %PORT% 的进程。
)

endlocal
exit /b 0