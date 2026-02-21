@echo off
chcp 65001 >nul
echo ========================================
echo 快速重启服务指南
echo ========================================
echo.

echo [检查] 当前服务状态...
echo.

netstat -an | findstr ":8080" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行 (端口 8080)
) else (
    echo ✗ Gateway 未运行
)

netstat -an | findstr ":8081" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ auth-service 正在运行 (端口 8081)
) else (
    echo ✗ auth-service 未运行
)

netstat -an | findstr ":8848" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ Nacos 正在运行 (端口 8848)
) else (
    echo ✗ Nacos 未运行
    echo   请先启动: cd docker ^&^& docker compose up -d
)

echo.
echo ========================================
echo 启动步骤
echo ========================================
echo.
echo 1. 启动 Gateway (在终端 1):
echo    cd backend
echo    mvn -pl gateway spring-boot:run
echo.
echo 2. 启动 auth-service (在终端 2):
echo    cd backend
echo    mvn -pl auth-service spring-boot:run
echo.
echo 3. 等待 30 秒，让服务注册到 Nacos
echo.
echo 4. 访问 Nacos 控制台验证:
echo    http://localhost:8848/nacos
echo    用户名: nacos
echo    密码: nacos
echo.
echo 5. 测试 Gateway 转发:
echo    curl http://localhost:8080/api/auth/health
echo.
echo ========================================
echo 重要提示
echo ========================================
echo.
echo - 服务必须持续运行，关闭终端窗口会导致服务停止
echo - 服务停止后，Nacos 会自动清理注册信息
echo - 服务启动后需要等待 10-30 秒才能注册
echo - 如果 Nacos 列表为空，说明服务未运行或未注册
echo.
pause
