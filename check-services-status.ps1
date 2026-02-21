# 检查服务状态
Write-Host "检查服务状态..." -ForegroundColor Cyan
Write-Host ""

# 检查 Gateway (8080)
Write-Host "[1] 检查 Gateway (端口 8080)..." -ForegroundColor Yellow
$gateway = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
if ($gateway) {
    Write-Host "  [OK] Gateway 正在运行" -ForegroundColor Green
    $process = Get-Process -Id $gateway.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "    进程: $($process.ProcessName) (PID: $($process.Id))" -ForegroundColor Gray
    }
} else {
    Write-Host "  [错误] Gateway 未运行" -ForegroundColor Red
    Write-Host "    请启动 Gateway 服务" -ForegroundColor Yellow
}

# 检查 Auth Service (8081)
Write-Host ""
Write-Host "[2] 检查 Auth Service (端口 8081)..." -ForegroundColor Yellow
$authService = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue
if ($authService) {
    Write-Host "  [OK] Auth Service 正在运行" -ForegroundColor Green
    $process = Get-Process -Id $authService.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "    进程: $($process.ProcessName) (PID: $($process.Id))" -ForegroundColor Gray
    }
} else {
    Write-Host "  [错误] Auth Service 未运行" -ForegroundColor Red
    Write-Host "    请启动 Auth Service: .\start-auth-service-debug.cmd" -ForegroundColor Yellow
}

# 检查 MySQL (3307)
Write-Host ""
Write-Host "[3] 检查 MySQL (端口 3307)..." -ForegroundColor Yellow
$mysql = Get-NetTCPConnection -LocalPort 3307 -ErrorAction SilentlyContinue
if ($mysql) {
    Write-Host "  [OK] MySQL 正在运行" -ForegroundColor Green
} else {
    Write-Host "  [错误] MySQL 未运行" -ForegroundColor Red
    Write-Host "    请启动 MySQL 服务" -ForegroundColor Yellow
}

# 检查 Nacos (8848)
Write-Host ""
Write-Host "[4] 检查 Nacos (端口 8848)..." -ForegroundColor Yellow
$nacos = Get-NetTCPConnection -LocalPort 8848 -ErrorAction SilentlyContinue
if ($nacos) {
    Write-Host "  [OK] Nacos 正在运行" -ForegroundColor Green
} else {
    Write-Host "  [警告] Nacos 未运行（可选）" -ForegroundColor Yellow
}

# 测试 Gateway 健康检查
Write-Host ""
Write-Host "[5] 测试 Gateway 连接..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/health" -Method GET -TimeoutSec 3 -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "  [OK] Gateway 响应正常" -ForegroundColor Green
    }
} catch {
    Write-Host "  [错误] Gateway 无响应: $($_.Exception.Message)" -ForegroundColor Red
}

# 测试 Auth Service 健康检查
Write-Host ""
Write-Host "[6] 测试 Auth Service 连接..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health" -Method GET -TimeoutSec 3 -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "  [OK] Auth Service 响应正常" -ForegroundColor Green
    }
} catch {
    Write-Host "  [错误] Auth Service 无响应: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "    请检查服务是否正常启动" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "检查完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
