@echo off
chcp 65001 >nul
echo ========================================
echo 检查所有服务状态
echo ========================================
echo.

echo [1] Docker 服务（Nacos, MySQL, Redis）...
docker ps --format "table {{.Names}}\t{{.Status}}" | findstr /i "nacos mysql redis"
echo.

echo [2] Gateway 端口（8080）...
netstat -ano | findstr ":8080" | findstr "LISTENING"
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行
) else (
    echo ✗ Gateway 未运行
)
echo.

echo [3] auth-service 端口（8081）...
netstat -ano | findstr ":8081" | findstr "LISTENING"
if %errorlevel% equ 0 (
    echo ✓ auth-service 正在运行
) else (
    echo ✗ auth-service 未运行
)
echo.

echo [4] brand-service 端口（8083）...
netstat -ano | findstr ":8083" | findstr "LISTENING"
if %errorlevel% equ 0 (
    echo ✓ brand-service 正在运行
) else (
    echo ✗ brand-service 未运行
)
echo.

echo ========================================
echo 提示：
echo - 如果 Gateway 未运行，请先启动: start-gateway.cmd
echo - 如果 auth-service 未运行，请启动: START_AUTH_SERVICE_FINAL.cmd
echo - 如果 brand-service 未运行，请启动: start-brand-service.cmd
echo ========================================
pause
