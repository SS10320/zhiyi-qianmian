@echo off
chcp 65001 >nul
echo ========================================
echo 测试 brand-service
echo ========================================
echo.

echo 1. 检查服务健康状态...
curl -s http://localhost:8083/actuator/health
echo.
echo.

echo 2. 检查服务是否注册到 Nacos...
echo 请访问 http://localhost:8848/nacos 查看服务列表
echo 默认账号：nacos / nacos
echo.

echo 3. 测试品牌服务接口...
curl -s http://localhost:8083/api/brand/health
echo.
echo.

pause
