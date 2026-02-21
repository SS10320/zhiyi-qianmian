@echo off
chcp 65001 >nul
echo ========================================
echo 启动 API Gateway 服务
echo ========================================
echo.

REM 检查是否在 backend 目录
if not exist "pom.xml" (
    echo ✗ 错误：请在 backend 目录运行此脚本
    echo   当前目录: %CD%
    pause
    exit /b 1
)

REM 检查 Gateway 是否已在运行
echo [1] 检查 Gateway 是否已在运行...
curl -s -o nul -w "%%{http_code}" http://localhost:8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo ⚠ Gateway 已在运行 (端口 8080)
    echo   如需重启，请先停止当前进程 (Ctrl+C)
    echo.
    set /p restart="是否要重启 Gateway? (y/n): "
    if /i not "%restart%"=="y" (
        echo 已取消启动
        pause
        exit /b 0
    )
) else (
    echo ✓ Gateway 未运行，准备启动...
)
echo.

REM 检查基础设施服务
echo [2] 检查基础设施服务...
curl -s -o nul -w "%%{http_code}" http://localhost:8848/nacos >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Nacos 正在运行
) else (
    echo ⚠ Nacos 未运行，Gateway 可能无法注册到服务发现
    echo   建议先启动基础设施: cd ..\docker ^&^& docker compose up -d
)
echo.

REM 启动 Gateway
echo [3] 启动 Gateway 服务...
echo    命令: mvn -pl gateway spring-boot:run
echo.
echo 提示：
echo - 等待看到 'Started GatewayServiceApplication' 表示启动成功
echo - 按 Ctrl+C 停止服务
echo - 启动后，访问 http://localhost:8080 测试
echo.
echo 正在启动...
echo.

mvn -pl gateway spring-boot:run

pause
