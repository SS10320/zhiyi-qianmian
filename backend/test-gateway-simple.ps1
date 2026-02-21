# 简单的 Gateway 测试脚本（在 backend 目录运行）
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "API Gateway 转发功能测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Gateway 是否运行
Write-Host "[0] 检查 Gateway 服务状态..." -ForegroundColor Yellow
try {
    $gatewayCheck = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 2 -ErrorAction SilentlyContinue
    Write-Host "✓ Gateway 正在运行 (端口 8080)" -ForegroundColor Green
} catch {
    Write-Host "✗ Gateway 未运行！请先启动 Gateway 服务" -ForegroundColor Red
    Write-Host "  启动命令: mvn -pl gateway spring-boot:run" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "提示：Gateway 未运行，无法进行测试" -ForegroundColor Yellow
    Write-Host "请先启动 Gateway 后再运行此脚本" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# 测试健康检查端点
Write-Host "[1] 测试: GET http://localhost:8080/api/auth/health" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/health" -Method GET -TimeoutSec 5
    Write-Host "✓ 成功！状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor Gray
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 503) {
        Write-Host "⚠ 503 Service Unavailable - Gateway 配置正常，但 auth-service 未运行或未注册到 Nacos" -ForegroundColor Yellow
    } elseif ($statusCode -eq 404) {
        Write-Host "✗ 404 Not Found - 路由配置可能有问题" -ForegroundColor Red
    } else {
        Write-Host "✗ 错误: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "[2] 测试: GET http://localhost:8080/api/auth/captcha" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/captcha" -Method GET -TimeoutSec 5
    Write-Host "✓ 成功！状态码: $($response.StatusCode)" -ForegroundColor Green
    $json = $response.Content | ConvertFrom-Json
    if ($json.code -eq 200) {
        Write-Host "✓ 验证码生成成功，Captcha ID: $($json.data.captchaId)" -ForegroundColor Green
    }
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 503) {
        Write-Host "⚠ 503 - auth-service 未运行" -ForegroundColor Yellow
    } else {
        Write-Host "✗ 错误: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "提示：" -ForegroundColor Yellow
Write-Host "1. 如果看到 503，请启动 auth-service: mvn -pl auth-service spring-boot:run" -ForegroundColor Gray
Write-Host "2. 如果看到 404，请检查 Gateway 路由配置" -ForegroundColor Gray
Write-Host "3. 查看 Nacos: http://localhost:8848/nacos (nacos/nacos)" -ForegroundColor Gray
