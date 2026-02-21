# 简单测试注册功能
Write-Host "测试注册功能..." -ForegroundColor Cyan
Write-Host ""

# 生成随机手机号
$randomPhone = "1" + (Get-Random -Minimum 3000000000 -Maximum 3999999999)
Write-Host "测试手机号: $randomPhone" -ForegroundColor Yellow

$body = @{
    phone = $randomPhone
    password = "test123456"
    username = "testuser"
    email = "test@example.com"
    agreedTerms = $true
    agreedPrivacy = $true
} | ConvertTo-Json

Write-Host ""
Write-Host "发送注册请求到: http://localhost:8081/api/auth/register" -ForegroundColor Gray

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8081/api/auth/register" -Method Post -Body $body -ContentType "application/json" -ErrorAction Stop
    Write-Host ""
    Write-Host "[成功] 注册成功！" -ForegroundColor Green
    Write-Host "响应: $($response | ConvertTo-Json)" -ForegroundColor Gray
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    $errorBody = $_.ErrorDetails.Message
    
    Write-Host ""
    if ($statusCode -eq 400) {
        Write-Host "[失败] 注册失败：手机号可能已存在或数据格式错误" -ForegroundColor Yellow
    } elseif ($statusCode -eq 500) {
        Write-Host "[失败] 服务器内部错误 (500)" -ForegroundColor Red
    } else {
        Write-Host "[失败] 请求失败，状态码: $statusCode" -ForegroundColor Red
    }
    
    Write-Host "错误详情: $errorBody" -ForegroundColor Gray
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 在浏览器中打开: http://localhost:3000/register" -ForegroundColor White
Write-Host "2. 填写注册信息并提交" -ForegroundColor White
Write-Host "3. 注册成功后应该自动跳转到登录页面" -ForegroundColor White
Write-Host "========================================" -ForegroundColor Cyan
