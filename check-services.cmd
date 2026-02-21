@echo off
chcp 65001 >nul
echo ========================================
echo 服务状态检查
echo ========================================
echo.

echo [1] 检查 Gateway (端口 8080)...
netstat -an | findstr ":8080" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行
) else (
    echo ✗ Gateway 未运行
    echo   启动命令: cd backend ^&^& mvn -pl gateway spring-boot:run
)
echo.

echo [2] 检查 auth-service (端口 8081)...
netstat -an | findstr ":8081" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ auth-service 正在运行
) else (
    echo ✗ auth-service 未运行
    echo   启动命令: cd backend ^&^& mvn -pl auth-service spring-boot:run
)
echo.

echo [3] 检查 Nacos (端口 8848)...
netstat -an | findstr ":8848" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ Nacos 正在运行
    echo   控制台: http://localhost:8848/nacos (nacos/nacos)
) else (
    echo ✗ Nacos 未运行
    echo   启动命令: cd docker ^&^& docker compose up -d
)
echo.

echo [4] 检查 MySQL (端口 3307)...
netstat -an | findstr ":3307" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ MySQL 正在运行
) else (
    echo ✗ MySQL 未运行
    echo   启动命令: cd docker ^&^& docker compose up -d
)
echo.

echo ========================================
echo 检查完成
echo ========================================
echo.
echo 提示：
echo - 如果 Gateway 未运行，请先启动 Gateway
echo - 如果 auth-service 未运行，请启动 auth-service
echo - 如果看到 500 错误，通常是 auth-service 未运行或未注册到 Nacos
echo - 访问 Nacos 控制台查看服务注册情况
echo.
pause
