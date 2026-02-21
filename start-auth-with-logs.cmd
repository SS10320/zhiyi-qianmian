@echo off
chcp 65001 >nul
echo ========================================
echo 启动 auth-service 并保存日志
echo ========================================
echo.

cd /d "%~dp0backend"

echo [步骤 1/3] 清理并编译...
call mvn clean install -pl auth-service -DskipTests > ..\auth-service-build.log 2>&1
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！错误日志已保存到: auth-service-build.log
    echo.
    echo 最后 50 行错误信息：
    powershell -Command "Get-Content '..\auth-service-build.log' -Tail 50"
    echo.
    pause
    exit /b 1
)
echo ✓ 编译成功

echo.
echo [步骤 2/3] 启动服务（日志将显示在下方）...
echo 注意：如果看到错误，请按 Ctrl+C 停止，然后查看完整日志
echo.
echo ========================================
echo 启动日志开始
echo ========================================
echo.

call mvn -pl auth-service spring-boot:run -e

echo.
echo ========================================
echo 服务已停止
echo ========================================
pause
