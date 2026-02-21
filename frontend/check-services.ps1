# 检查服务状态
# 使用 UTF-8 编码保存此文件
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "检查服务状态..." -ForegroundColor Cyan

Write-Host ""
Write-Host "[1] 检查 Gateway (8080)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/gateway/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "[OK] Gateway 运行中" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Gateway 未运行或无法访问" -ForegroundColor Red
    Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Gray
}

Write-Host ""
Write-Host "[2] 检查 Auth Service (8081)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "[OK] Auth Service 运行中" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Auth Service 未运行或无法访问" -ForegroundColor Red
    Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Gray
}

Write-Host ""
Write-Host "[3] 测试验证码接口..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/captcha" -Method GET -TimeoutSec 5 -ErrorAction Stop
    $content = $response.Content | ConvertFrom-Json
    if ($content.code -eq 200) {
        Write-Host "[OK] 验证码接口正常" -ForegroundColor Green
        Write-Host "  - captchaId: $($content.data.captchaId)" -ForegroundColor Gray
        Write-Host "  - imageBase64 长度: $($content.data.imageBase64.Length)" -ForegroundColor Gray
    } else {
        Write-Host "[ERROR] 验证码接口返回错误" -ForegroundColor Red
        Write-Host "  错误信息: $($content.message)" -ForegroundColor Gray
    }
} catch {
    Write-Host "[ERROR] 验证码接口请求失败" -ForegroundColor Red
    Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Gray
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "  响应内容: $responseBody" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "完成" -ForegroundColor Cyan
