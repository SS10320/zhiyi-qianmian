@echo off
chcp 65001 >nul
echo ========================================
echo 启动 auth-service（方案二：已移除 Nacos Config）
echo ========================================
echo.

cd /d "%~dp0backend"

echo [1/3] 清理并编译...
call mvn clean install -pl auth-service -DskipTests
if %errorlevel% neq 0 (
    echo.
    echo ❌ 编译失败！请检查错误信息。
    pause
    exit /b 1
)

echo.
echo [2/3] 启动 auth-service...
echo 注意：已临时移除 Nacos Config 依赖，只使用 Discovery
echo.
call mvn -pl auth-service spring-boot:run

pause
