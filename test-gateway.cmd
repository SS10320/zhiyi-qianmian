@echo off
chcp 65001 >nul
echo API Gateway 转发功能测试
echo.

REM 检查 Gateway 是否运行
echo [检查] Gateway 服务状态...
curl -s -o nul -w "%%{http_code}" http://localhost:8080 >nul 2>&1
if %errorlevel% neq 0 (
    echo ✗ Gateway 未运行！
    echo   请先运行: cd backend ^&^& mvn -pl gateway spring-boot:run
    echo   或运行: powershell -ExecutionPolicy Bypass -File start-gateway.ps1
    pause
    exit /b 1
)
echo ✓ Gateway 正在运行
echo.

REM 测试健康检查端点
echo [测试 1] GET http://localhost:8080/api/auth/health
curl -s http://localhost:8080/api/auth/health
echo.
echo.

REM 测试验证码接口
echo [测试 2] GET http://localhost:8080/api/auth/captcha
curl -s http://localhost:8080/api/auth/captcha
echo.
echo.

echo 测试完成
echo.
echo 提示：
echo - 如果看到 503，说明 Gateway 配置正常，但 auth-service 未运行
echo - 如果看到 404，说明路由配置可能有问题
echo - 如果看到 JSON 响应，说明转发成功
echo.
pause
