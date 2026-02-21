@echo off
chcp 65001 >nul
echo ========================================
echo 测试：完全禁用 Nacos，验证问题根源
echo ========================================
echo.
echo 已临时禁用：
echo   - Nacos Discovery (@EnableDiscoveryClient 已注释)
echo   - Nacos Discovery 配置 (enabled: false)
echo.
echo 如果这次能启动成功，说明问题在 Nacos
echo 如果仍然失败，说明问题在其他依赖
echo.

cd /d "%~dp0backend"

echo [步骤 1/2] 清理并编译...
call mvn clean install -pl auth-service -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！
    pause
    exit /b 1
)

echo.
echo [步骤 2/2] 启动服务（无 Nacos）...
echo.
call mvn -pl auth-service spring-boot:run

pause
