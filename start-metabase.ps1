# Metabase 启动脚本 (Windows PowerShell)
# 用于快速启动 Metabase Docker 容器

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Metabase 数据可视化工具启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Docker 是否运行
try {
    docker ps | Out-Null
    Write-Host "✓ Docker 正在运行" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker 未运行，请先启动 Docker Desktop" -ForegroundColor Red
    exit 1
}

# 检查是否已有 Metabase 容器
$existingContainer = docker ps -a --filter "name=metabase" --format "{{.Names}}"
if ($existingContainer -eq "metabase") {
    Write-Host "发现已存在的 Metabase 容器" -ForegroundColor Yellow
    $running = docker ps --filter "name=metabase" --format "{{.Names}}"
    if ($running -eq "metabase") {
        Write-Host "Metabase 已在运行中" -ForegroundColor Green
        Write-Host ""
        Write-Host "访问地址: http://localhost:3000" -ForegroundColor Cyan
        Write-Host "查看日志: docker logs -f metabase" -ForegroundColor Yellow
        Write-Host "停止服务: docker stop metabase" -ForegroundColor Yellow
        exit 0
    } else {
        Write-Host "启动已存在的容器..." -ForegroundColor Yellow
        docker start metabase
        Start-Sleep -Seconds 3
    }
} else {
    Write-Host "创建新的 Metabase 容器..." -ForegroundColor Yellow
    Write-Host ""
    
    docker run -d `
      -p 3000:3000 `
      -e "MB_DB_TYPE=mysql" `
      -e "MB_DB_DBNAME=zhiyi_qianmian" `
      -e "MB_DB_PORT=3307" `
      -e "MB_DB_USER=root" `
      -e "MB_DB_PASS=rt10320A@" `
      -e "MB_DB_HOST=host.docker.internal" `
      --name metabase `
      --restart unless-stopped `
      metabase/metabase:latest
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Metabase 容器创建成功" -ForegroundColor Green
    } else {
        Write-Host "✗ Metabase 容器创建失败" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "等待 Metabase 启动（首次启动可能需要 1-2 分钟）..." -ForegroundColor Yellow

# 等待服务启动
$maxAttempts = 60
$attempt = 0
$started = $false

while ($attempt -lt $maxAttempts) {
    Start-Sleep -Seconds 2
    $attempt++
    
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:3000/api/health" -TimeoutSec 2 -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            $started = $true
            break
        }
    } catch {
        # 继续等待
    }
    
    if ($attempt % 10 -eq 0) {
        Write-Host "  已等待 $attempt 秒..." -ForegroundColor Gray
    }
}

Write-Host ""
if ($started) {
    Write-Host "========================================" -ForegroundColor Green
    Write-Host "   ✓ Metabase 启动成功！" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "访问地址: http://localhost:3000" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "常用命令：" -ForegroundColor Yellow
    Write-Host "  查看日志: docker logs -f metabase" -ForegroundColor White
    Write-Host "  停止服务: docker stop metabase" -ForegroundColor White
    Write-Host "  重启服务: docker restart metabase" -ForegroundColor White
    Write-Host "  删除容器: docker stop metabase && docker rm metabase" -ForegroundColor White
    Write-Host ""
    
    # 询问是否打开浏览器
    $openBrowser = Read-Host "是否在浏览器中打开 Metabase？(Y/N)"
    if ($openBrowser -eq "Y" -or $openBrowser -eq "y") {
        Start-Process "http://localhost:3000"
    }
} else {
    Write-Host "========================================" -ForegroundColor Yellow
    Write-Host "   Metabase 正在启动中..." -ForegroundColor Yellow
    Write-Host "========================================" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "首次启动可能需要较长时间，请稍候..." -ForegroundColor Yellow
    Write-Host "访问地址: http://localhost:3000" -ForegroundColor Cyan
    Write-Host "查看日志: docker logs -f metabase" -ForegroundColor Yellow
    Write-Host ""
}
