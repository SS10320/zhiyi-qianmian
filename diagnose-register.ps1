# 诊断注册问题
Write-Host "诊断注册问题..." -ForegroundColor Cyan
Write-Host ""

# 1. 检查服务是否运行
Write-Host "[1] 检查服务状态..." -ForegroundColor Yellow
$authService = netstat -ano | findstr ":8081" | findstr "LISTENING"
if ($authService) {
    Write-Host "  [OK] auth-service (8081) 正在运行" -ForegroundColor Green
} else {
    Write-Host "  [X] auth-service (8081) 未运行" -ForegroundColor Red
    Write-Host "  请先启动 auth-service" -ForegroundColor Yellow
    exit 1
}

# 2. 测试注册接口
Write-Host ""
Write-Host "[2] 测试注册接口..." -ForegroundColor Yellow

# 生成随机手机号
$randomPhone = "1" + (Get-Random -Minimum 5000000000 -Maximum 5999999999)
$body = @{
    phone = $randomPhone
    password = "test123456"
    username = "testuser"
    email = "test@example.com"
    agreedTerms = $true
    agreedPrivacy = $true
} | ConvertTo-Json

Write-Host "  测试手机号: $randomPhone" -ForegroundColor Gray

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/api/auth/register" `
        -Method Post `
        -Body $body `
        -ContentType "application/json" `
        -ErrorAction Stop
    
    Write-Host "  [成功] HTTP 状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "  响应内容: $($response.Content)" -ForegroundColor Gray
    
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    $errorStream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($errorStream)
    $errorBody = $reader.ReadToEnd()
    
    Write-Host "  [失败] HTTP 状态码: $statusCode" -ForegroundColor Red
    Write-Host "  错误内容: $errorBody" -ForegroundColor Yellow
    
    if ($statusCode -eq 500) {
        Write-Host ""
        Write-Host "  [诊断] 500 错误可能的原因：" -ForegroundColor Yellow
        Write-Host "    1. BusinessException 类未正确编译" -ForegroundColor White
        Write-Host "    2. 导入语句有问题" -ForegroundColor White
        Write-Host "    3. 数据库操作失败" -ForegroundColor White
        Write-Host "    4. 其他运行时异常" -ForegroundColor White
        Write-Host ""
        Write-Host "  请检查 auth-service 的日志，查看具体的错误堆栈" -ForegroundColor Cyan
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "诊断完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
