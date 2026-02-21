# 启动所有必需的服务
Write-Host "启动智译千面服务..." -ForegroundColor Cyan

# 检查 Java 环境
Write-Host "`n[1] 检查 Java 环境..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "[OK] Java 已安装" -ForegroundColor Green
    Write-Host "  $javaVersion" -ForegroundColor Gray
} catch {
    Write-Host "[ERROR] 未找到 Java，请先安装 JDK 17+" -ForegroundColor Red
    exit 1
}

# 检查 Maven 环境
Write-Host "`n[2] 检查 Maven 环境..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    Write-Host "[OK] Maven 已安装" -ForegroundColor Green
} catch {
    Write-Host "[WARN] 未找到 Maven，某些功能可能无法使用" -ForegroundColor Yellow
}

# 检查服务端口
Write-Host "`n[3] 检查服务端口..." -ForegroundColor Yellow

$port8080 = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
if ($port8080) {
    Write-Host "[INFO] 端口 8080 (Gateway) 已被占用" -ForegroundColor Yellow
} else {
    Write-Host "[OK] 端口 8080 (Gateway) 可用" -ForegroundColor Green
}

$port8081 = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue
if ($port8081) {
    Write-Host "[INFO] 端口 8081 (Auth Service) 已被占用" -ForegroundColor Yellow
} else {
    Write-Host "[OK] 端口 8081 (Auth Service) 可用" -ForegroundColor Green
}

Write-Host "`n[4] 启动服务..." -ForegroundColor Yellow
Write-Host "请按照以下顺序启动服务：" -ForegroundColor Cyan
Write-Host "  1. 先启动 Gateway (端口 8080)" -ForegroundColor White
Write-Host "  2. 再启动 Auth Service (端口 8081)" -ForegroundColor White
Write-Host "  3. 最后启动前端 (端口 3000)" -ForegroundColor White

Write-Host "`n启动命令：" -ForegroundColor Cyan
Write-Host "  .\start-gateway.cmd" -ForegroundColor White
Write-Host "  .\start-auth-service.cmd" -ForegroundColor White
Write-Host "  cd frontend; npm run dev" -ForegroundColor White

Write-Host "`n提示：每个服务需要在单独的终端窗口中运行" -ForegroundColor Yellow
Write-Host "完成" -ForegroundColor Cyan
