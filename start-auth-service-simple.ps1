# 简化版启动脚本（PowerShell）
Write-Host "启动 auth-service 服务..." -ForegroundColor Cyan
Write-Host ""

# 切换到 backend 目录
$backendDir = Join-Path $PSScriptRoot "backend"
if (-not (Test-Path $backendDir)) {
    Write-Host "[错误] 找不到 backend 目录" -ForegroundColor Red
    Write-Host "当前目录: $PSScriptRoot" -ForegroundColor Gray
    exit 1
}

Set-Location $backendDir
Write-Host "[信息] 工作目录: $backendDir" -ForegroundColor Gray

# 检查 Java
Write-Host "[检查] Java 环境..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    if (-not $javaVersion) {
        throw "Java 未找到"
    }
    Write-Host "[OK] Java 已安装" -ForegroundColor Green
} catch {
    Write-Host "[错误] Java 未安装或未配置到 PATH" -ForegroundColor Red
    Write-Host "请安装 JDK 17 或更高版本" -ForegroundColor Yellow
    exit 1
}

# 检查 Maven
Write-Host "[检查] Maven 环境..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    if (-not $mvnVersion) {
        throw "Maven 未找到"
    }
    Write-Host "[OK] Maven 已安装" -ForegroundColor Green
} catch {
    Write-Host "[错误] Maven 未安装或未配置到 PATH" -ForegroundColor Red
    Write-Host "请安装 Maven 并配置到 PATH" -ForegroundColor Yellow
    exit 1
}

# 检查端口
Write-Host "[检查] 端口 8081..." -ForegroundColor Yellow
$port8081 = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue
if ($port8081) {
    Write-Host "[警告] 端口 8081 已被占用" -ForegroundColor Yellow
    $process = Get-Process -Id $port8081.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "  进程: $($process.ProcessName) (PID: $($process.Id))" -ForegroundColor Gray
    }
    Write-Host ""
    $continue = Read-Host "是否继续启动？(y/n)"
    if ($continue -ne "y") {
        exit 0
    }
} else {
    Write-Host "[OK] 端口 8081 可用" -ForegroundColor Green
}

# 启动服务
Write-Host ""
Write-Host "[启动] auth-service..." -ForegroundColor Yellow
Write-Host "提示：" -ForegroundColor Cyan
Write-Host "  - 等待看到 'Started AuthServiceApplication' 表示启动成功" -ForegroundColor White
Write-Host "  - 按 Ctrl+C 停止服务" -ForegroundColor White
Write-Host ""

# 执行 Maven 命令
mvn -pl auth-service spring-boot:run
