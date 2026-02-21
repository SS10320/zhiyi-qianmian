# 服务接口测试脚本

Write-Host "========================================"
Write-Host "服务接口测试"
Write-Host "========================================"
Write-Host ""

# 测试 brand-service
Write-Host "1. 测试 brand-service 健康检查..."
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8083/api/brand/health" -UseBasicParsing
    Write-Host "   ✅ Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)"
} catch {
    Write-Host "   ❌ Error: $_" -ForegroundColor Red
}
Write-Host ""

# 测试 data-service
Write-Host "2. 测试 data-service 健康检查..."
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8084/actuator/health" -UseBasicParsing
    Write-Host "   ✅ Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)"
} catch {
    Write-Host "   ❌ Error: $_" -ForegroundColor Red
}
Write-Host ""

# 测试 Gateway
Write-Host "3. 测试 Gateway 健康检查..."
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -UseBasicParsing -TimeoutSec 2
    Write-Host "   ✅ Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)"
} catch {
    Write-Host "   ⚠️  Gateway 尚未启动或无法访问" -ForegroundColor Yellow
}
Write-Host ""

# 测试通过 Gateway 访问 brand-service
Write-Host "4. 测试通过 Gateway 访问 brand-service..."
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/brand/health" -UseBasicParsing -TimeoutSec 2
    Write-Host "   ✅ Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)"
} catch {
    Write-Host "   ⚠️  Gateway 尚未启动或无法访问" -ForegroundColor Yellow
}
Write-Host ""

# 测试通过 Gateway 访问 data-service
Write-Host "5. 测试通过 Gateway 访问 data-service..."
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/data/market/trends?market=CN&days=30" -UseBasicParsing -TimeoutSec 2
    Write-Host "   ✅ Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "   Response: $($response.Content)"
} catch {
    Write-Host "   ⚠️  Gateway 尚未启动或无法访问" -ForegroundColor Yellow
}
Write-Host ""

Write-Host "========================================"
Write-Host "测试完成"
Write-Host "========================================"
