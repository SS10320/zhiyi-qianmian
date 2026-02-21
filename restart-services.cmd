@echo off
chcp 65001 >nul
echo ========================================
echo 重启服务并注册到 Nacos
echo ========================================
echo.

echo [1] 检查基础设施服务...
cd docker
docker compose ps
echo.

echo [2] 检查 Gateway 服务状态...
netstat -an | findstr ":8080" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行
    echo   如需重启，请先停止 Gateway (Ctrl+C)，然后运行:
    echo   cd backend ^&^& mvn -pl gateway spring-boot:run
) else (
    echo ✗ Gateway 未运行
    echo   启动命令: cd backend ^&^& mvn -pl gateway spring-boot:run
)
echo.

echo [3] 检查 auth-service 服务状态...
netstat -an | findstr ":8081" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo ✓ auth-service 正在运行
    echo   如需重启，请先停止 auth-service (Ctrl+C)，然后运行:
    echo   cd backend ^&^& mvn -pl auth-service spring-boot:run
) else (
    echo ✗ auth-service 未运行
    echo   启动命令: cd backend ^&^& mvn -pl auth-service spring-boot:run
)
echo.

echo ========================================
echo 服务注册说明
echo ========================================
echo.
echo 服务启动后，需要等待 10-30 秒才能注册到 Nacos
echo.
echo 验证步骤:
echo 1. 访问 Nacos 控制台: http://localhost:8848/nacos
echo 2. 登录: nacos / nacos
echo 3. 进入 "服务管理" -^> "服务列表"
echo 4. 应该看到 gateway-service 和 auth-service
echo.
echo 如果服务列表为空，请:
echo 1. 确保基础设施服务正在运行 (docker compose ps)
echo 2. 重启 Gateway 服务
echo 3. 重启 auth-service 服务
echo 4. 等待 30 秒后刷新 Nacos 控制台
echo.
pause
