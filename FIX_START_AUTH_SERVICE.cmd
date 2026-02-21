@echo off
chcp 65001 >nul
echo ========================================
echo 修复并启动 auth-service
echo ========================================
echo.

REM 确保在项目根目录（脚本所在目录）
cd /d "%~dp0"
echo [当前工作目录] %CD%
echo.

REM 检查 backend 目录是否存在
if not exist "backend" (
    echo ❌ 错误：找不到 backend 目录！
    echo 请确保在项目根目录下运行此脚本。
    echo.
    pause
    exit /b 1
)

echo [步骤 1/3] 切换到 backend 目录...
cd backend
echo [当前目录] %CD%
echo.

echo [步骤 2/3] 清理并编译 auth-service...
call mvn clean install -pl auth-service -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！请查看上面的错误信息。
    echo.
    pause
    exit /b 1
)

echo.
echo ✓ 编译成功！
echo.

echo [步骤 3/3] 启动 auth-service...
echo.
echo 注意：请观察启动日志，查找以下信息：
echo   - "Started AuthServiceApplication" = 启动成功
echo   - "factoryBeanObjectType" = 仍有 Redis 冲突（应该已解决）
echo   - "Fail to connect server" = Nacos 连接失败
echo.
echo 启动后等待 10-30 秒，然后在 Nacos 控制台查看服务列表
echo.
echo ========================================
call mvn -pl auth-service spring-boot:run

pause
