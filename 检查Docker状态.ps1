# Docker 状态检查脚本
# 用于快速诊断 Docker 是否正常运行

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Docker 状态检查工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查 Docker 是否安装
Write-Host "1. 检查 Docker 是否安装..." -ForegroundColor Yellow
try {
    $dockerVersion = docker --version 2>&1
    Write-Host "   ✓ Docker 已安装: $dockerVersion" -ForegroundColor Green
} catch {
    Write-Host "   ✗ Docker 未安装或不在 PATH 中" -ForegroundColor Red
    Write-Host "   请访问 https://www.docker.com/products/docker-desktop/ 下载安装" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# 2. 检查 Docker 守护进程是否运行
Write-Host "2. 检查 Docker 守护进程..." -ForegroundColor Yellow
try {
    $dockerInfo = docker info 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   ✓ Docker 守护进程正在运行" -ForegroundColor Green
    } else {
        Write-Host "   ✗ Docker 守护进程未运行" -ForegroundColor Red
        Write-Host "   请启动 Docker Desktop" -ForegroundColor Yellow
        exit 1
    }
} catch {
    Write-Host "   ✗ 无法连接到 Docker 守护进程" -ForegroundColor Red
    Write-Host "   请确保 Docker Desktop 正在运行" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# 3. 检查 Docker 版本信息
Write-Host "3. Docker 版本信息:" -ForegroundColor Yellow
try {
    docker version --format "   Server Version: {{.Server.Version}}"
    docker version --format "   Client Version: {{.Client.Version}}"
} catch {
    Write-Host "   无法获取版本信息" -ForegroundColor Yellow
}

Write-Host ""

# 4. 检查运行中的容器
Write-Host "4. 检查运行中的容器..." -ForegroundColor Yellow
try {
    $containers = docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
    if ($containers -match "NAMES") {
        Write-Host $containers -ForegroundColor White
    } else {
        Write-Host "   当前没有运行中的容器" -ForegroundColor Gray
    }
} catch {
    Write-Host "   ✗ 无法列出容器" -ForegroundColor Red
}

Write-Host ""

# 5. 检查 Metabase 容器状态
Write-Host "5. 检查 Metabase 容器..." -ForegroundColor Yellow
$metabaseRunning = docker ps --filter "name=metabase" --format "{{.Names}}"
$metabaseStopped = docker ps -a --filter "name=metabase" --format "{{.Names}}"

if ($metabaseRunning -eq "metabase") {
    Write-Host "   ✓ Metabase 容器正在运行" -ForegroundColor Green
    $metabaseInfo = docker ps --filter "name=metabase" --format "   ID: {{.ID}}`n   状态: {{.Status}}`n   端口: {{.Ports}}"
    Write-Host $metabaseInfo -ForegroundColor White
} elseif ($metabaseStopped -eq "metabase") {
    Write-Host "   ⚠ Metabase 容器存在但未运行" -ForegroundColor Yellow
    Write-Host "   运行以下命令启动: docker start metabase" -ForegroundColor Cyan
} else {
    Write-Host "   ℹ Metabase 容器不存在" -ForegroundColor Gray
    Write-Host "   运行启动脚本创建容器: .\start-metabase.ps1" -ForegroundColor Cyan
}

Write-Host ""

# 6. 检查端口占用
Write-Host "6. 检查端口 3000 占用情况..." -ForegroundColor Yellow
$port3000 = netstat -ano | findstr ":3000" | findstr "LISTENING"
if ($port3000) {
    Write-Host "   ⚠ 端口 3000 已被占用:" -ForegroundColor Yellow
    Write-Host $port3000 -ForegroundColor White
} else {
    Write-Host "   ✓ 端口 3000 可用" -ForegroundColor Green
}

Write-Host ""

# 7. 检查系统托盘中的 Docker 图标
Write-Host "7. 系统托盘检查..." -ForegroundColor Yellow
Write-Host "   请检查系统托盘（右下角）是否有 Docker 图标" -ForegroundColor White
Write-Host "   - 绿色图标 = Docker 正在运行 ✓" -ForegroundColor Green
Write-Host "   - 灰色图标 = Docker 正在启动中..." -ForegroundColor Yellow
Write-Host "   - 无图标 = Docker 未运行 ✗" -ForegroundColor Red

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   检查完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 提供下一步建议
if ($LASTEXITCODE -eq 0 -and $metabaseRunning -ne "metabase") {
    Write-Host "建议操作：" -ForegroundColor Yellow
    Write-Host "   1. 运行启动脚本: .\start-metabase.ps1" -ForegroundColor Cyan
    Write-Host "   2. 或手动启动: docker start metabase" -ForegroundColor Cyan
} elseif ($metabaseRunning -eq "metabase") {
    Write-Host "Metabase 已运行，访问: http://localhost:3000" -ForegroundColor Green
}
