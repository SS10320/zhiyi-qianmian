# 简化版 Gateway 测试脚本（无交互）
Write-Host "API Gateway 转发功能测试" -ForegroundColor Cyan
Write-Host ""

# 检查 Gateway 是否运行
Write-Host "[检查] Gateway 服务状态..." -ForegroundColor Yellow
try {
    $gatewayCheck = Invoke-WebRequest -Uri "http://localhost:8080" -Method GET -TimeoutSec 2 -ErrorAction SilentlyContinue
    Write-Host "✓ Gateway 正在运行" -ForegroundColor Green
} catch {
    Write-Host "✗ Gateway 未运行！" -ForegroundColor Red
    Write-Host "  请先运行: mvn -pl gateway spring-boot:run" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# 测试健康检查端点
Write-Host "[测试 1] GET http://localhost:8080/api/auth/health" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/health" -Method GET -TimeoutSec 5
    Write-Host "✓ 成功！状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "响应: $($response.Content)" -ForegroundColor Gray
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    if ($statusCode -eq 503) {
        Write-Host "⚠ 503 - Gateway 配置正常，但 auth-service 未运行" -ForegroundColor Yellow
    } elseif ($statusCode -eq 404) {
        Write-Host "✗ 404 - 路由配置可能有问题" -ForegroundColor Red
    } else {
        Write-Host "✗ 错误: $($_.Exception.Message)" -ForegroundColor Red
    }
}
Write-Host ""

# 测试验证码接口
Write-Host "[测试 2] GET http://localhost:8080/api/auth/captcha" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/captcha" -Method GET -TimeoutSec 5
    Write-Host "✓ 成功！状态码: $($response.StatusCode)" -ForegroundColor Green
    $json = $response.Content | ConvertFrom-Json
    if ($json.code -eq 200) {
        Write-Host "✓ 验证码生成成功" -ForegroundColor Green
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
Write-Host "测试完成" -ForegroundColor Cyan
