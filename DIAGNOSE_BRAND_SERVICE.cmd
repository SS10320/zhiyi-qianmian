@echo off
chcp 65001 >nul
echo ========================================
echo 诊断 brand-service 问题
echo ========================================
echo.

echo [1] 检查 brand-service 端口（8083）...
netstat -ano | findstr ":8083" | findstr "LISTENING"
if %errorlevel% equ 0 (
    echo ✓ brand-service 正在运行
) else (
    echo ✗ brand-service 未运行
)
echo.

echo [2] 检查 Gateway 端口（8080）...
netstat -ano | findstr ":8080" | findstr "LISTENING"
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行
) else (
    echo ✗ Gateway 未运行
    echo   请先启动 Gateway: start-gateway.cmd
    pause
    exit /b 1
)
echo.

echo [3] 检查 Nacos 端口（8848）...
netstat -ano | findstr ":8848" | findstr "LISTENING"
if %errorlevel% equ 0 (
    echo ✓ Nacos 正在运行
) else (
    echo ✗ Nacos 未运行
    echo   请先启动 Docker 服务: cd docker ^&^& docker compose up -d
)
echo.

echo [4] 测试 brand-service 健康检查（直接访问）...
curl -s http://localhost:8083/api/brand/health 2>nul
if %errorlevel% equ 0 (
    echo ✓ brand-service 健康检查成功
) else (
    echo ✗ brand-service 健康检查失败（服务可能未启动）
)
echo.

echo [5] 测试 Gateway 路由（通过 Gateway）...
curl -s http://localhost:8080/api/brand/health 2>nul
if %errorlevel% equ 0 (
    echo ✓ Gateway 路由成功
) else (
    echo ✗ Gateway 路由失败
    echo   可能原因：
    echo   1. brand-service 未注册到 Nacos
    echo   2. brand-service 路径配置不匹配
    echo   3. brand-service 未启动
)
echo.

echo ========================================
echo 诊断完成
echo ========================================
echo.
echo 如果 brand-service 未运行，请执行：
echo   start-brand-service.cmd
echo.
echo 如果 brand-service 运行但未注册，请检查：
echo   1. Nacos 是否运行
echo   2. application.yml 中的 Nacos 配置
echo   3. 启动日志中的错误信息
echo.
pause
