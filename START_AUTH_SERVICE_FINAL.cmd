@echo off
chcp 65001 >nul
echo ========================================
echo 启动 auth-service（最终版本）
echo ========================================
echo.
echo 已完成的修复：
echo   ✓ 升级 Spring Cloud Alibaba 到 2023.0.1.0
echo   ✓ 修复 common 模块编译错误
echo   ✓ 修复 gateway 模块编译错误
echo   ✓ 修复 translation-service 编译错误
echo   ✓ 修复 brand-service 编译错误
echo   ✓ 临时跳过 data-service（待修复）
echo.
echo 当前版本：
echo   - Spring Boot: 3.2.0
echo   - Spring Cloud: 2023.0.0
echo   - Spring Cloud Alibaba: 2023.0.1.0
echo.

cd /d "%~dp0backend"

echo [步骤 1/2] 确认编译成功...
if not exist "auth-service\target\auth-service-1.0.0.jar" (
    echo 编译 auth-service...
    call mvn clean install -pl auth-service -DskipTests
    if %errorlevel% neq 0 (
        echo.
        echo ❌ 编译失败！
        pause
        exit /b 1
    )
)

echo.
echo [步骤 2/2] 启动 auth-service...
echo.
echo 观察启动日志：
echo   ✅ "Started AuthServiceApplication" = 成功
echo   ✅ "Nacos discovery server address" = Nacos 连接成功
echo   ❌ "factoryBeanObjectType" = 仍有问题（应该已解决）
echo   ❌ "Fail to connect server" = Nacos 连接失败
echo.
echo 启动后等待 10-30 秒，然后在 Nacos 控制台查看服务列表
echo.
echo ========================================
call mvn -pl auth-service spring-boot:run

pause
