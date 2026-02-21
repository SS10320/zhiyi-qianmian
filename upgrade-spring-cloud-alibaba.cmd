@echo off
chcp 65001 >nul
echo ========================================
echo 升级 Spring Cloud Alibaba
echo ========================================
echo.
echo 当前版本：2022.0.0.0
echo 目标版本：2023.0.1.0（兼容 Spring Boot 3.2.0）
echo.

cd /d "%~dp0backend"

echo [步骤 1/3] 清理本地仓库缓存...
call mvn dependency:purge-local-repository -DreResolve=false
echo.

echo [步骤 2/3] 清理并重新编译...
call mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！可能是版本不兼容。
    echo.
    echo 如果 2023.0.1.0 不可用，可以尝试：
    echo   1. 降级 Spring Boot 到 3.1.5
    echo   2. 或使用其他版本号
    echo.
    pause
    exit /b 1
)

echo.
echo ✓ 编译成功！
echo.

echo [步骤 3/3] 验证依赖版本...
call mvn dependency:tree -pl auth-service 2>&1 | findstr /i "spring-cloud-alibaba" | Select-Object -First 5
echo.

echo ========================================
echo 升级完成！
echo ========================================
echo.
echo 下一步：测试启动 auth-service
echo   mvn -pl auth-service spring-boot:run
echo.
pause
