@echo off
chcp 65001 >nul
echo ========================================
echo 测试 brand-service 路由
echo ========================================
echo.

echo [1] 检查 brand-service 是否运行...
netstat -ano | findstr ":8083" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ brand-service 正在运行
) else (
    echo ✗ brand-service 未运行
    echo   请先启动: start-brand-service.cmd
    pause
    exit /b 1
)
echo.

echo [2] 检查 Gateway 是否运行...
netstat -ano | findstr ":8080" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行
) else (
    echo ✗ Gateway 未运行
    echo   请先启动: start-gateway.cmd
    pause
    exit /b 1
)
echo.

echo [3] 测试直接访问 brand-service...
echo 请求: http://localhost:8083/api/brand/health
curl -s http://localhost:8083/api/brand/health
echo.
echo.

echo [4] 测试通过 Gateway 访问...
echo 请求: http://localhost:8080/api/brand/health
curl -s http://localhost:8080/api/brand/health
echo.
echo.

echo ========================================
echo 测试完成
echo ========================================
echo.
echo 如果看到 JSON 响应，说明路由正常
echo 如果看到错误，请检查：
echo   1. brand-service 是否注册到 Nacos
echo   2. Gateway 日志中的错误信息
echo.
pause
