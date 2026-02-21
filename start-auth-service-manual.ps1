# 手动启动 auth-service（如果自动启动失败）
Write-Host "手动启动 auth-service..." -ForegroundColor Cyan

# 切换到 backend 目录
$backendDir = "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\backend"
Set-Location $backendDir

# 检查端口
Write-Host "`n[检查] 端口 8081 是否被占用..." -ForegroundColor Yellow
$port8081 = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue
if ($port8081) {
    Write-Host "[警告] 端口 8081 已被占用" -ForegroundColor Yellow
    Write-Host "  进程ID: $($port8081.OwningProcess)" -ForegroundColor Gray
    $process = Get-Process -Id $port8081.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "  进程名: $($process.ProcessName)" -ForegroundColor Gray
        Write-Host "  如需停止，请运行: Stop-Process -Id $($port8081.OwningProcess)" -ForegroundColor Gray
    }
    Write-Host ""
    $continue = Read-Host "是否继续启动？(y/n)"
    if ($continue -ne "y") {
        exit
    }
}

# 检查编译产物
Write-Host "`n[检查] 编译产物..." -ForegroundColor Yellow
$jarFile = "auth-service\target\auth-service-1.0.0.jar"
if (-not (Test-Path $jarFile)) {
    Write-Host "[错误] 未找到编译产物: $jarFile" -ForegroundColor Red
    Write-Host "请先运行: cd auth-service; mvn clean package -DskipTests" -ForegroundColor Yellow
    exit 1
}
Write-Host "[OK] 找到编译产物" -ForegroundColor Green

# 启动服务
Write-Host "`n[启动] auth-service..." -ForegroundColor Yellow
Write-Host "提示：" -ForegroundColor Cyan
Write-Host "  - 等待看到 'Started AuthServiceApplication' 表示启动成功" -ForegroundColor White
Write-Host "  - 按 Ctrl+C 停止服务" -ForegroundColor White
Write-Host "  - 启动后需要等待 10-30 秒才能注册到 Nacos" -ForegroundColor White
Write-Host ""

# 使用 Maven 启动
mvn -pl auth-service spring-boot:run
