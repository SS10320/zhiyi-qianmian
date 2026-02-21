@echo off
chcp 65001 >nul
echo ========================================
echo 构建品牌管理服务 (brand-service)
echo ========================================
echo.

cd /d "%~dp0backend"

echo [步骤 1/3] 清理并编译 brand-service...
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

echo [步骤 2/3] 检查编译产物...
if exist "brand-service\target\brand-service-1.0.0.jar" (
    echo ✓ JAR 文件已生成
) else (
    echo ❌ JAR 文件未找到
    pause
    exit /b 1
)

echo.
echo [步骤 3/3] 启动 brand-service...
echo.
echo 配置信息：
echo   - 端口: 8083
echo   - 服务名: brand-service
echo   - Nacos: localhost:8848
echo   - 数据库: localhost:3307/zhiyi_qianmian
echo.
echo 观察启动日志：
echo   ✅ "Started BrandServiceApplication" = 成功
echo   ✅ "Nacos discovery server address" = Nacos 连接成功
echo   ❌ "factoryBeanObjectType" = 仍有问题（应该已解决）
echo   ❌ "Fail to connect server" = Nacos 连接失败
echo.
echo 启动后等待 10-30 秒，然后在 Nacos 控制台查看服务列表
echo.
echo ========================================
call mvn -pl brand-service spring-boot:run

pause
