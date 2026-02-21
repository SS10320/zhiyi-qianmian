@echo off
chcp 65001 >nul
echo ========================================
echo API Gateway 转发功能测试
echo ========================================
echo.

REM 1. 检查 Gateway 是否运行
echo [1/5] 检查 Gateway 服务状态...
curl -s -o nul -w "%%{http_code}" http://localhost:8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Gateway 正在运行 (端口 8080)
) else (
    echo ✗ Gateway 未运行，请先启动 Gateway 服务
    echo   启动命令: cd backend ^&^& mvn -pl gateway spring-boot:run
    pause
    exit /b 1
)

REM 2. 检查 auth-service 是否运行
echo [2/5] 检查 auth-service 服务状态...
curl -s -o nul -w "%%{http_code}" http://localhost:8081/api/auth/health >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ auth-service 正在运行 (端口 8081)
) else (
    echo ✗ auth-service 未运行，请先启动 auth-service
    echo   启动命令: cd backend ^&^& mvn -pl auth-service spring-boot:run
    echo.
    echo 继续测试 Gateway 转发（即使 auth-service 未运行）...
)

REM 3. 测试 Gateway 根路径
echo [3/5] 测试 Gateway 根路径...
echo   请求: GET http://localhost:8080
curl -s -w "\n   状态码: %%{http_code}\n" http://localhost:8080
echo.

REM 4. 测试通过 Gateway 转发到 auth-service
echo [4/5] 测试 Gateway 转发到 auth-service...
echo   请求: GET http://localhost:8080/api/auth/health
curl -s -w "\n   状态码: %%{http_code}\n" http://localhost:8080/api/auth/health
echo.

REM 5. 测试验证码接口
echo [5/5] 测试验证码接口...
echo   请求: GET http://localhost:8080/api/auth/captcha
curl -s -w "\n   状态码: %%{http_code}\n" http://localhost:8080/api/auth/captcha
echo.

echo ========================================
echo 测试完成
echo ========================================
echo.
echo 提示：
echo 1. 如果看到 503 错误，请确保 auth-service 已启动并注册到 Nacos
echo 2. 如果看到 404 错误，请检查 Gateway 路由配置
echo 3. 查看 Nacos 控制台: http://localhost:8848/nacos (nacos/nacos)
echo    确认 gateway-service 和 auth-service 都已注册
echo.
pause
