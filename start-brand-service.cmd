@echo off
chcp 65001 >nul
echo ========================================
echo 启动品牌管理服务 (brand-service)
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

echo [步骤 1/2] 编译 brand-service...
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

echo [步骤 2/2] 启动 brand-service...
echo.
echo 配置信息：
echo   - 端口: 8083
echo   - 服务名: brand-service
echo   - Nacos: localhost:8848
echo   - Controller 路径: /api/brand/**
echo.
echo 观察启动日志，查找以下信息：
echo   ✓ "Started BrandServiceApplication"
echo   ✓ "register finished" (Nacos 注册成功)
echo.
echo ========================================
call mvn -pl brand-service spring-boot:run

pause
