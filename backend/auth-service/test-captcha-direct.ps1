# 直接测试 auth-service 验证码接口（绕过网关）
Write-Host "直接测试 auth-service 验证码接口..." -ForegroundColor Cyan

$url = "http://localhost:8081/api/auth/captcha"

Write-Host ""
Write-Host "[测试] GET $url" -ForegroundColor Yellow

try {
    $response = Invoke-WebRequest -Uri $url -Method GET -TimeoutSec 10 -ErrorAction Stop
    Write-Host "[OK] 请求成功，状态码: $($response.StatusCode)" -ForegroundColor Green
    
    $content = $response.Content | ConvertFrom-Json
    Write-Host ""
    Write-Host "响应内容:" -ForegroundColor Cyan
    Write-Host "  code: $($content.code)" -ForegroundColor Gray
    Write-Host "  message: $($content.message)" -ForegroundColor Gray
    
    if ($content.code -eq 200 -and $content.data) {
        Write-Host ""
        Write-Host "[成功] 验证码生成成功" -ForegroundColor Green
        Write-Host "  captchaId: $($content.data.captchaId)" -ForegroundColor Gray
        Write-Host "  imageBase64 长度: $($content.data.imageBase64.Length)" -ForegroundColor Gray
        Write-Host "  imageBase64 前缀: $($content.data.imageBase64.Substring(0, [Math]::Min(50, $content.data.imageBase64.Length)))..." -ForegroundColor Gray
    } else {
        Write-Host ""
        Write-Host "[错误] 验证码生成失败" -ForegroundColor Red
        Write-Host "  错误信息: $($content.message)" -ForegroundColor Gray
    }
} catch {
    Write-Host ""
    Write-Host "[错误] 请求失败" -ForegroundColor Red
    Write-Host "  错误类型: $($_.Exception.GetType().FullName)" -ForegroundColor Gray
    Write-Host "  错误消息: $($_.Exception.Message)" -ForegroundColor Gray
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  HTTP 状态码: $statusCode" -ForegroundColor Gray
        
        try {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $responseBody = $reader.ReadToEnd()
            Write-Host "  响应内容: $responseBody" -ForegroundColor Gray
        } catch {
            Write-Host "  无法读取响应内容" -ForegroundColor Gray
        }
    }
}

Write-Host ""
Write-Host "完成" -ForegroundColor Cyan
