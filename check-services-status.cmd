@echo off
chcp 65001 >nul
echo ========================================
echo 检查服务状态
echo ========================================
echo.

echo [1] 检查 Docker 服务（Nacos, MySQL, Redis）...
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | findstr /i "nacos mysql redis"
echo.

echo [2] 检查 auth-service 端口（8081）...
netstat -an | findstr ":8081"
if %errorlevel% equ 0 (
    echo ✓ auth-service 端口 8081 正在监听
) else (
    echo ✗ auth-service 端口 8081 未监听（服务可能未启动）
)
echo.

echo [3] 检查 gateway 端口（8080）...
netstat -an | findstr ":8080"
if %errorlevel% equ 0 (
    echo ✓ gateway 端口 8080 正在监听
) else (
    echo ✗ gateway 端口 8080 未监听（服务可能未启动）
)
echo.

echo [4] 检查 Nacos 控制台...
curl -s http://localhost:8848/nacos/v1/ns/service/list?pageNo=1^&pageSize=10 2>nul
if %errorlevel% equ 0 (
    echo ✓ Nacos API 可访问
) else (
    echo ✗ Nacos API 不可访问
)
echo.

echo ========================================
echo 提示：
echo - 如果 auth-service 未启动，请运行: restart-auth-service.cmd
echo - 如果 gateway 未启动，请运行: start-gateway.cmd
echo - 访问 Nacos 控制台: http://localhost:8848/nacos (nacos/nacos)
echo ========================================
pause
