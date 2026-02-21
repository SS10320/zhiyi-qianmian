# 测试验证码接口
Write-Host "测试验证码接口..." -ForegroundColor Cyan

$url = "http://localhost:8080/api/auth/captcha"

Write-Host "`n[1] 测试网关路由..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri $url -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "[OK] 网关路由正常，状态码: $($response.StatusCode)" -ForegroundColor Green
    
    $content = $response.Content | ConvertFrom-Json
    if ($content.code -eq 200) {
        Write-Host "[OK] 验证码生成成功" -ForegroundColor Green
        Write-Host "  - captchaId: $($content.data.captchaId)" -ForegroundColor Gray
        Write-Host "  - imageBase64: $($content.data.imageBase64.Substring(0, [Math]::Min(50, $content.data.imageBase64.Length)))..." -ForegroundColor Gray
    } else {
        Write-Host "[ERROR] 验证码生成失败: $($content.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "[ERROR] 请求失败: $($_.Exception.Message)" -ForegroundColor Red
    
    Write-Host "`n[2] 检查服务状态..." -ForegroundColor Yellow
    Write-Host "  - Gateway (8080): " -NoNewline
    try {
        $gatewayHealth = Invoke-WebRequest -Uri "http://localhost:8080/gateway/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
        Write-Host "运行中" -ForegroundColor Green
    } catch {
        Write-Host "未运行" -ForegroundColor Red
    }
    
    Write-Host "  - Auth Service (8081): " -NoNewline
    try {
        $authHealth = Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
        Write-Host "运行中" -ForegroundColor Green
    } catch {
        Write-Host "未运行" -ForegroundColor Red
    }
}

Write-Host "`n完成" -ForegroundColor Cyan
