@echo off
chcp 65001 >nul
echo ========================================
echo 测试 brand-service 修复
echo ========================================
echo.

REM 确保在项目根目录
cd /d "%~dp0"

if not exist "backend" (
    echo ❌ 错误：找不到 backend 目录！
    pause
    exit /b 1
)

cd backend

echo [步骤 1/3] 清理并重新编译 brand-service...
echo.
call mvn clean install -pl brand-service -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！请查看错误信息。
    pause
    exit /b 1
)

echo.
echo ✓ 编译成功！
echo.

echo [步骤 2/3] 启动 brand-service...
echo.
echo 修复内容：
echo   ✅ 移除了 @MapperScan（所有 Mapper 接口都已使用 @Mapper 注解）
echo   ✅ 避免 factoryBeanObjectType 错误
echo.
echo 观察启动日志，查找以下信息：
echo   ✓ "Started BrandServiceApplication"
echo   ✓ "register finished" (Nacos 注册成功)
echo   ✗ 不应该再看到 "factoryBeanObjectType" 错误
echo.
echo ========================================
call mvn -pl brand-service spring-boot:run

pause
