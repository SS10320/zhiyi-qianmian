# 检查 auth-service 日志和状态
Write-Host "检查 auth-service 状态..." -ForegroundColor Cyan
Write-Host ""

# 1. 检查服务是否运行
Write-Host "[1] 检查服务端口..." -ForegroundColor Yellow
$authService = netstat -ano | findstr ":8081" | findstr "LISTENING"
if ($authService) {
    Write-Host "  [OK] auth-service (8081) 正在运行" -ForegroundColor Green
} else {
    Write-Host "  [X] auth-service (8081) 未运行" -ForegroundColor Red
    Write-Host "  请先启动 auth-service" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "[2] 重要提示：" -ForegroundColor Yellow
Write-Host "  请查看运行 auth-service 的终端窗口，找到最新的错误日志" -ForegroundColor White
Write-Host "  错误日志通常包含：" -ForegroundColor White
Write-Host "    - java.lang.Exception" -ForegroundColor Gray
Write-Host "    - Caused by:" -ForegroundColor Gray
Write-Host "    - at com.zhiyiqianmian.auth" -ForegroundColor Gray
Write-Host ""
Write-Host "[3] 测试注册接口..." -ForegroundColor Yellow

# 测试新用户注册
$randomPhone = "1" + (Get-Random -Minimum 6000000000 -Maximum 6999999999)
$randomUser = "user" + (Get-Random -Minimum 1000 -Maximum 9999)
$body = @{
    phone = $randomPhone
    password = "test123456"
    username = $randomUser
    email = "$randomUser@test.com"
    agreedTerms = $true
    agreedPrivacy = $true
} | ConvertTo-Json

Write-Host "  测试数据: 手机号=$randomPhone, 用户名=$randomUser" -ForegroundColor Gray

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/api/auth/register" `
        -Method Post `
        -Body $body `
        -ContentType "application/json" `
        -ErrorAction Stop
    
    Write-Host "  [成功] HTTP 状态码: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "  响应: $($response.Content)" -ForegroundColor Gray
    
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    $errorStream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($errorStream)
    $errorBody = $reader.ReadToEnd()
    
    Write-Host "  [失败] HTTP 状态码: $statusCode" -ForegroundColor $(if ($statusCode -eq 409 -or $statusCode -eq 400) { "Yellow" } else { "Red" })
    Write-Host "  错误内容: $errorBody" -ForegroundColor Yellow
    
    if ($statusCode -eq 500) {
        Write-Host ""
        Write-Host "  [诊断] 500 错误 - 请检查：" -ForegroundColor Red
        Write-Host "    1. auth-service 是否使用了最新编译的代码" -ForegroundColor White
        Write-Host "    2. 查看 auth-service 日志中的完整错误堆栈" -ForegroundColor White
        Write-Host "    3. 确认 BusinessException 类是否存在" -ForegroundColor White
        Write-Host "    4. 确认 DataIntegrityViolationException 导入是否正确" -ForegroundColor White
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "如果仍然返回 500 错误：" -ForegroundColor Yellow
Write-Host "1. 停止 auth-service (Ctrl+C)" -ForegroundColor White
Write-Host "2. 重新编译: mvn clean compile -pl auth-service -DskipTests" -ForegroundColor White
Write-Host "3. 重新启动: mvn -pl auth-service spring-boot:run" -ForegroundColor White
Write-Host "4. 查看启动日志，确认没有编译错误" -ForegroundColor White
Write-Host "========================================" -ForegroundColor Cyan
