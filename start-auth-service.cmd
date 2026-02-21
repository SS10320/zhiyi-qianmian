@echo off
chcp 65001 >nul
echo ========================================
echo 启动 auth-service 服务
echo ========================================
echo.

REM 切换到 backend 目录
cd /d "%~dp0backend"
if not exist "pom.xml" (
    echo ✗ 错误：无法找到 backend/pom.xml
    echo   当前目录: %CD%
    echo   请确保在项目根目录运行此脚本
    pause
    exit /b 1
)

REM 检查 auth-service 是否已在运行
echo [检查] auth-service 是否已在运行...
netstat -an | findstr ":8081" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ⚠ auth-service 已在运行 (端口 8081)
    echo   如需重启，请先停止当前进程 (Ctrl+C)
    pause
    exit /b 0
)

echo ✓ auth-service 未运行，正在启动...
echo.
echo 提示：
echo - 等待看到 'Started AuthServiceApplication' 表示启动成功
echo - 按 Ctrl+C 停止服务
echo - 启动后需要等待 10-30 秒才能注册到 Nacos
echo - 访问 Nacos 控制台验证: http://localhost:8848/nacos
echo.

REM 执行启动命令
mvn -pl auth-service spring-boot:run

pause
