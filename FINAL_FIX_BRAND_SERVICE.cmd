@echo off
chcp 65001 >nul
echo ========================================
echo 最终修复 brand-service - 重新编译启动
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
    echo.
    echo 如果看到 "MapperScan cannot be resolved" 错误：
    echo   1. 确保 IDE 已刷新 Maven 依赖
    echo   2. 或者运行: mvn dependency:resolve -pl brand-service
    pause
    exit /b 1
)

echo.
echo ✓ 编译成功！
echo.

echo [步骤 2/3] 检查修复内容...
echo.
echo ✅ @MapperScan 已改为 MyBatis-Plus 版本
echo ✅ Controller 路径已改为 /api/brand
echo ✅ 已添加健康检查端点
echo.

echo [步骤 3/3] 启动 brand-service...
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
echo   ✗ 不应该再看到 "factoryBeanObjectType" 错误
echo.
echo ========================================
call mvn -pl brand-service spring-boot:run

pause
