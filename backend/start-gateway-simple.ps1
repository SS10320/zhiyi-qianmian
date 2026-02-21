# 简化版 Gateway 启动脚本（无交互）
Write-Host "启动 API Gateway 服务..." -ForegroundColor Cyan
Write-Host ""

# 自动切换到 backend 目录（如果不在的话）
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendPath = Join-Path $scriptPath "backend"
if (Test-Path $backendPath) {
    Set-Location $backendPath
    Write-Host "已切换到 backend 目录: $PWD" -ForegroundColor Gray
}

# 检查是否在 backend 目录（包含 pom.xml）
if (-not (Test-Path "pom.xml")) {
    Write-Host "✗ 错误：无法找到 backend/pom.xml" -ForegroundColor Red
    Write-Host "  当前目录: $PWD" -ForegroundColor Yellow
    Write-Host "  请确保在项目根目录或 backend 目录运行此脚本" -ForegroundColor Yellow
    exit 1
}

# 检查 Gateway 是否已在运行
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 2 -ErrorAction SilentlyContinue
    Write-Host "⚠ Gateway 已在运行 (端口 8080)" -ForegroundColor Yellow
    Write-Host "如需重启，请先停止当前进程（Ctrl+C）" -ForegroundColor Gray
    exit 0
} catch {
    Write-Host "✓ Gateway 未运行，正在启动..." -ForegroundColor Green
}

Write-Host ""
Write-Host "提示：" -ForegroundColor Cyan
Write-Host "- 等待看到 'Started GatewayServiceApplication' 表示启动成功" -ForegroundColor Gray
Write-Host "- 按 Ctrl+C 停止服务" -ForegroundColor Gray
Write-Host ""

# 执行启动命令
mvn -pl gateway spring-boot:run
