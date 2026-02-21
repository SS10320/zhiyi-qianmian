# 检查环境配置
Write-Host "检查开发环境..." -ForegroundColor Cyan
Write-Host ""

$errors = @()

# 检查 Java
Write-Host "[1] 检查 Java..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    if ($javaVersion) {
        Write-Host "  [OK] Java 已安装" -ForegroundColor Green
        Write-Host "  $javaVersion" -ForegroundColor Gray
        
        # 检查 Java 版本
        $versionMatch = $javaVersion -match "version ""(\d+)"
        if ($versionMatch) {
            $majorVersion = [int]$matches[1]
            if ($majorVersion -lt 17) {
                Write-Host "  [警告] Java 版本过低，建议使用 JDK 17+" -ForegroundColor Yellow
            }
        }
    } else {
        throw "Java 未找到"
    }
} catch {
    Write-Host "  [错误] Java 未安装或未配置到 PATH" -ForegroundColor Red
    Write-Host "  请安装 JDK 17 或更高版本" -ForegroundColor Yellow
    Write-Host "  下载地址: https://adoptium.net/" -ForegroundColor Gray
    $errors += "Java"
}

# 检查 Maven
Write-Host ""
Write-Host "[2] 检查 Maven..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    if ($mvnVersion) {
        Write-Host "  [OK] Maven 已安装" -ForegroundColor Green
        Write-Host "  $mvnVersion" -ForegroundColor Gray
    } else {
        throw "Maven 未找到"
    }
} catch {
    Write-Host "  [错误] Maven 未安装或未配置到 PATH" -ForegroundColor Red
    Write-Host "  请安装 Maven 并配置到 PATH" -ForegroundColor Yellow
    Write-Host "  下载地址: https://maven.apache.org/download.cgi" -ForegroundColor Gray
    $errors += "Maven"
}

# 检查 MySQL
Write-Host ""
Write-Host "[3] 检查 MySQL (端口 3307)..." -ForegroundColor Yellow
$mysqlPort = Get-NetTCPConnection -LocalPort 3307 -ErrorAction SilentlyContinue
if ($mysqlPort) {
    Write-Host "  [OK] MySQL 在运行" -ForegroundColor Green
} else {
    Write-Host "  [警告] MySQL 未运行或端口 3307 不可访问" -ForegroundColor Yellow
    Write-Host "  请确保 MySQL 在端口 3307 运行" -ForegroundColor Gray
}

# 检查端口占用
Write-Host ""
Write-Host "[4] 检查服务端口..." -ForegroundColor Yellow

$port8080 = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue
if ($port8080) {
    Write-Host "  [信息] 端口 8080 (Gateway) 已被占用" -ForegroundColor Yellow
} else {
    Write-Host "  [OK] 端口 8080 (Gateway) 可用" -ForegroundColor Green
}

$port8081 = Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue
if ($port8081) {
    Write-Host "  [信息] 端口 8081 (Auth Service) 已被占用" -ForegroundColor Yellow
    $process = Get-Process -Id $port8081.OwningProcess -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "    进程: $($process.ProcessName) (PID: $($process.Id))" -ForegroundColor Gray
    }
} else {
    Write-Host "  [OK] 端口 8081 (Auth Service) 可用" -ForegroundColor Green
}

# 检查编译产物
Write-Host ""
Write-Host "[5] 检查编译产物..." -ForegroundColor Yellow
$jarFile = "backend\auth-service\target\auth-service-1.0.0.jar"
if (Test-Path $jarFile) {
    Write-Host "  [OK] 找到编译产物: $jarFile" -ForegroundColor Green
    $fileInfo = Get-Item $jarFile
    Write-Host "    大小: $([math]::Round($fileInfo.Length / 1MB, 2)) MB" -ForegroundColor Gray
    Write-Host "    修改时间: $($fileInfo.LastWriteTime)" -ForegroundColor Gray
} else {
    Write-Host "  [警告] 未找到编译产物" -ForegroundColor Yellow
    Write-Host "  需要先编译: cd backend; mvn clean package -DskipTests" -ForegroundColor Gray
}

# 总结
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
if ($errors.Count -eq 0) {
    Write-Host "[OK] 环境检查通过" -ForegroundColor Green
    Write-Host ""
    Write-Host "可以尝试启动服务：" -ForegroundColor Cyan
    Write-Host "  .\start-auth-service-debug.cmd" -ForegroundColor White
} else {
    Write-Host "[错误] 发现以下问题：" -ForegroundColor Red
    foreach ($error in $errors) {
        Write-Host "  - $error" -ForegroundColor Red
    }
    Write-Host ""
    Write-Host "请先安装缺失的软件，然后重新运行此脚本检查" -ForegroundColor Yellow
}
Write-Host "========================================" -ForegroundColor Cyan
