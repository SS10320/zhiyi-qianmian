@echo off
chcp 65001 >nul
echo ========================================
echo 测试升级后的 auth-service
echo ========================================
echo.

cd /d "%~dp0backend"

echo 启动 auth-service（已升级 Spring Cloud Alibaba 到 2023.0.1.0）...
echo.
echo 观察启动日志：
echo   ✅ "Started AuthServiceApplication" = 成功
echo   ❌ "factoryBeanObjectType" = 仍有问题
echo   ❌ "Could not find artifact" = 版本不存在，需要调整
echo.
echo ========================================
call mvn -pl auth-service spring-boot:run

pause
