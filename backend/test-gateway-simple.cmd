@echo off
chcp 65001 >nul
echo 测试 Gateway API 转发...
echo.

echo [1] 测试: GET http://localhost:8080/api/auth/health
curl -s -w "\n状态码: %%{http_code}\n" http://localhost:8080/api/auth/health
echo.

echo [2] 测试: GET http://localhost:8080/api/auth/captcha
curl -s -w "\n状态码: %%{http_code}\n" http://localhost:8080/api/auth/captcha
echo.

echo 提示：
echo 1. 如果看到 503，请启动 auth-service: mvn -pl auth-service spring-boot:run
echo 2. 如果看到 404，请检查 Gateway 路由配置
echo 3. 查看 Nacos: http://localhost:8848/nacos (nacos/nacos)
echo.
pause
