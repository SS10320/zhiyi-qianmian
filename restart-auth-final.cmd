@echo off
chcp 65001 >nul
echo ========================================
echo 启动 auth-service（最终修复版本）
echo ========================================
echo.
echo 已应用以下修复：
echo   ✓ 移除 Nacos Config 依赖
echo   ✓ 排除 Redis 自动配置
echo   ✓ 排除 Nacos Discovery 中的 Redis 传递依赖
echo.

REM 确保在项目根目录
cd /d "%~dp0"

if not exist "backend" (
    echo ❌ 错误：找不到 backend 目录！
    pause
    exit /b 1
)

cd backend

echo [步骤 1/3] 清理并重新编译...
call mvn clean install -pl auth-service -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！请查看错误信息。
    pause
    exit /b 1
)

echo.
echo ✓ 编译成功！
echo.

echo [步骤 2/3] 启动 auth-service...
echo.
echo 注意观察启动日志：
echo   ✅ "Started AuthServiceApplication" = 成功
echo   ❌ "factoryBeanObjectType" = 仍有问题（需要进一步排查）
echo   ❌ "Fail to connect server" = Nacos 连接问题
echo.
echo ========================================
call mvn -pl auth-service spring-boot:run

echo.
echo ========================================
echo 服务已停止
echo ========================================
pause
