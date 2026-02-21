@echo off
chcp 65001 >nul
echo 启动 API Gateway 服务...
echo.

REM 切换到 backend 目录
cd /d "%~dp0backend"
if not exist "pom.xml" (
    echo ✗ 错误：无法找到 backend/pom.xml
    echo   当前目录: %CD%
    pause
    exit /b 1
)

REM 检查 Gateway 是否已在运行
echo [检查] Gateway 是否已在运行...
curl -s -o nul -w "%%{http_code}" http://localhost:8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo ⚠ Gateway 已在运行 (端口 8080)
    echo   如需重启，请先停止当前进程 (Ctrl+C)
    pause
    exit /b 0
)

echo ✓ Gateway 未运行，正在启动...
echo.
echo 提示：
echo - 等待看到 'Started GatewayServiceApplication' 表示启动成功
echo - 按 Ctrl+C 停止服务
echo.

REM 执行启动命令
mvn -pl gateway spring-boot:run

pause
