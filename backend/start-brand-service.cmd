@echo off
chcp 65001 >nul
echo ========================================
echo 启动 brand-service
echo ========================================
echo.

cd /d "%~dp0"
cd backend

echo 检查 Docker 服务状态...
docker ps --filter "name=mysql-server" --format "table {{.Names}}\t{{.Status}}" 2>nul
if %errorlevel% neq 0 (
    echo [错误] Docker 未运行或无法访问
    echo 请确保 Docker Desktop 正在运行
    pause
    exit /b 1
)

echo.
echo 启动 brand-service...
mvn -pl brand-service spring-boot:run

pause
