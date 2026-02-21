@echo off
chcp 65001 >nul
echo ========================================
echo 启动 auth-service 服务 (调试模式)
echo ========================================
echo.

REM 切换到 backend 目录
cd /d "%~dp0backend"
if not exist "pom.xml" (
    echo [错误] 无法找到 backend/pom.xml
    echo 当前目录: %CD%
    echo 请确保在项目根目录运行此脚本
    pause
    exit /b 1
)

echo [检查] 当前目录: %CD%
echo [检查] Java 环境...
java -version
if %errorlevel% neq 0 (
    echo [错误] Java 未安装或未配置到 PATH
    echo 请安装 JDK 17 或更高版本
    pause
    exit /b 1
)

echo [检查] Maven 环境...
mvn -version
if %errorlevel% neq 0 (
    echo [错误] Maven 未安装或未配置到 PATH
    echo 请安装 Maven 并配置到 PATH
    pause
    exit /b 1
)

REM 检查 auth-service 是否已在运行
echo.
echo [检查] auth-service 是否已在运行...
netstat -an | findstr ":8081" | findstr "LISTENING" >nul
if %errorlevel% equ 0 (
    echo [警告] 端口 8081 已被占用
    echo 如需重启，请先停止当前进程
    echo.
    echo 查找占用端口的进程...
    netstat -ano | findstr ":8081" | findstr "LISTENING"
    echo.
    pause
    exit /b 0
)

echo [OK] 端口 8081 可用
echo.

REM 检查编译产物
echo [检查] 编译产物...
if exist "auth-service\target\auth-service-1.0.0.jar" (
    echo [OK] 找到编译产物
) else (
    echo [警告] 未找到编译产物，将自动编译
    echo 正在编译...
    call mvn -pl auth-service clean package -DskipTests
    if %errorlevel% neq 0 (
        echo [错误] 编译失败
        pause
        exit /b 1
    )
)

echo.
echo [启动] auth-service...
echo 提示：
echo - 等待看到 'Started AuthServiceApplication' 表示启动成功
echo - 按 Ctrl+C 停止服务
echo - 启动后需要等待 10-30 秒才能注册到 Nacos
echo.

REM 执行启动命令
echo [执行] mvn -pl auth-service spring-boot:run
echo.
mvn -pl auth-service spring-boot:run

if %errorlevel% neq 0 (
    echo.
    echo [错误] 启动失败，退出码: %errorlevel%
    pause
)

pause
