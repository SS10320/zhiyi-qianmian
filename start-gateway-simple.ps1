# 启动 Gateway 服务
Write-Host "启动 Gateway 服务..." -ForegroundColor Cyan
Write-Host ""

# 检查 Gateway 是否已在运行
$gateway = netstat -ano | findstr ":8080" | findstr "LISTENING"
if ($gateway) {
    Write-Host "[警告] Gateway (8080) 已经在运行" -ForegroundColor Yellow
    Write-Host "进程信息: $gateway" -ForegroundColor Gray
    exit 0
}

Write-Host "[提示] Gateway 配置信息:" -ForegroundColor Yellow
Write-Host "  端口: 8080" -ForegroundColor Gray
Write-Host "  路由: /api/auth/** -> auth-service" -ForegroundColor Gray
Write-Host "  路由: /api/translation/** -> translation-service" -ForegroundColor Gray
Write-Host ""
Write-Host "[注意] Gateway 需要 Nacos 服务发现" -ForegroundColor Yellow
Write-Host "  如果 Nacos 未运行，Gateway 可能无法正常工作" -ForegroundColor Yellow
Write-Host ""

# 切换到 backend 目录
$backendPath = "backend"
if (-not (Test-Path $backendPath)) {
    Write-Host "[错误] 找不到 backend 目录" -ForegroundColor Red
    Write-Host "当前目录: $(Get-Location)" -ForegroundColor Gray
    exit 1
}

Set-Location $backendPath
Write-Host "[1] 切换到 backend 目录" -ForegroundColor Green
Write-Host ""

Write-Host "[2] 启动 Gateway..." -ForegroundColor Yellow
Write-Host "   请等待服务启动完成..." -ForegroundColor Gray
Write-Host ""

# 启动 Gateway
mvn -pl gateway spring-boot:run
