# API Gateway 转发测试脚本
# 使用方法：在项目根目录的 PowerShell 中运行 .\test-gateway-api.ps1
# 或者在 backend 目录运行 ..\test-gateway-api.ps1

$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
if ($PWD.Path -ne $scriptPath) {
    Write-Host "当前目录: $PWD" -ForegroundColor Yellow
    Write-Host "脚本目录: $scriptPath" -ForegroundColor Yellow
    Write-Host "切换到脚本目录..." -ForegroundColor Yellow
    Set-Location $scriptPath
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "API Gateway 转发功能测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查 Gateway 是否运行
Write-Host "[1/5] 检查 Gateway 服务状态..." -ForegroundColor Yellow
try {
    $gatewayResponse = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 3 -ErrorAction SilentlyContinue
    Write-Host "✓ Gateway 正在运行 (端口 8080)" -ForegroundColor Green
} catch {
    Write-Host "✗ Gateway 未运行，请先启动 Gateway 服务" -ForegroundColor Red
    Write-Host "  启动命令: cd backend && mvn -pl gateway spring-boot:run" -ForegroundColor Yellow
    exit 1
}

# 2. 检查 auth-service 是否运行
Write-Host "[2/5] 检查 auth-service 服务状态..." -ForegroundColor Yellow
try {
    $authResponse = Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health" -Method GET -TimeoutSec 3 -ErrorAction SilentlyContinue
    Write-Host "✓ auth-service 正在运行 (端口 8081)" -ForegroundColor Green
} catch {
    Write-Host "✗ auth-service 未运行，请先启动 auth-service" -ForegroundColor Red
    Write-Host "  启动命令: cd backend && mvn -pl auth-service spring-boot:run" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "继续测试 Gateway 转发（即使 auth-service 未运行）..." -ForegroundColor Yellow
}

# 3. 测试 Gateway 健康检查端点（如果存在）
Write-Host "[3/5] 测试 Gateway 根路径..." -ForegroundColor Yellow
try {
    $rootResponse = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 3
    Write-Host "  状态码: $($rootResponse.StatusCode)" -ForegroundColor Gray
    if ($rootResponse.StatusCode -eq 404) {
        Write-Host "  ✓ 正常：根路径返回 404（无匹配路由）" -ForegroundColor Green
    }
} catch {
    Write-Host "  ✗ 无法访问 Gateway" -ForegroundColor Red
}

# 4. 测试通过 Gateway 转发到 auth-service
Write-Host "[4/5] 测试 Gateway 转发到 auth-service..." -ForegroundColor Yellow
Write-Host "  请求: GET http://localhost:8080/api/auth/health" -ForegroundColor Gray
try {
    $gatewayAuthResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/health" -Method GET -TimeoutSec 5
    Write-Host "  ✓ 转发成功！" -ForegroundColor Green
    Write-Host "  状态码: $($gatewayAuthResponse.StatusCode)" -ForegroundColor Gray
    Write-Host "  响应内容: $($gatewayAuthResponse.Content)" -ForegroundColor Gray
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 503) {
        Write-Host "  ⚠ 转发配置正常，但 auth-service 未运行或未注册到 Nacos" -ForegroundColor Yellow
        Write-Host "  状态码: 503 Service Unavailable" -ForegroundColor Gray
    } elseif ($statusCode -eq 404) {
        Write-Host "  ⚠ 路由未匹配，请检查 Gateway 路由配置" -ForegroundColor Yellow
        Write-Host "  状态码: 404 Not Found" -ForegroundColor Gray
    } else {
        Write-Host "  ✗ 转发失败" -ForegroundColor Red
        Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Gray
    }
}

# 5. 测试验证码接口（GET 请求，无需认证）
Write-Host "[5/5] 测试验证码接口..." -ForegroundColor Yellow
Write-Host "  请求: GET http://localhost:8080/api/auth/captcha" -ForegroundColor Gray
try {
    $captchaResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/captcha" -Method GET -TimeoutSec 5
    Write-Host "  ✓ 转发成功！" -ForegroundColor Green
    Write-Host "  状态码: $($captchaResponse.StatusCode)" -ForegroundColor Gray
    $captchaJson = $captchaResponse.Content | ConvertFrom-Json
    if ($captchaJson.code -eq 200) {
        Write-Host "  ✓ 验证码生成成功" -ForegroundColor Green
        Write-Host "  Captcha ID: $($captchaJson.data.captchaId)" -ForegroundColor Gray
    }
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 503) {
        Write-Host "  ⚠ auth-service 未运行或未注册到 Nacos" -ForegroundColor Yellow
    } else {
        Write-Host "  ✗ 请求失败: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "提示：" -ForegroundColor Yellow
Write-Host "1. 如果看到 503 错误，请确保 auth-service 已启动并注册到 Nacos" -ForegroundColor Gray
Write-Host "2. 如果看到 404 错误，请检查 Gateway 路由配置" -ForegroundColor Gray
Write-Host "3. 查看 Nacos 控制台: http://localhost:8848/nacos (nacos/nacos)" -ForegroundColor Gray
Write-Host "   确认 gateway-service 和 auth-service 都已注册" -ForegroundColor Gray
