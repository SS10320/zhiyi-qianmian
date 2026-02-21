# 测试注册功能
Write-Host "测试注册功能..." -ForegroundColor Cyan
Write-Host ""

# 检查服务状态
Write-Host "[1] 检查服务状态..." -ForegroundColor Yellow
$services = @(
    @{Name="Gateway"; Port=8080},
    @{Name="Auth-Service"; Port=8081},
    @{Name="Translation-Service"; Port=8082},
    @{Name="Frontend"; Port=3000}
)

$allRunning = $true
foreach ($service in $services) {
    $result = netstat -ano | findstr ":$($service.Port)" | findstr "LISTENING"
    if ($result) {
        Write-Host "  [OK] $($service.Name) (端口 $($service.Port)) 正在运行" -ForegroundColor Green
    } else {
        Write-Host "  [X] $($service.Name) (端口 $($service.Port)) 未运行" -ForegroundColor Red
        $allRunning = $false
    }
}

Write-Host ""

if (-not $allRunning) {
    Write-Host "[警告] 部分服务未启动，可能影响测试" -ForegroundColor Yellow
    Write-Host ""
}

# 测试注册接口
Write-Host "[2] 测试注册接口..." -ForegroundColor Yellow

# 生成随机手机号（避免重复注册）
$randomPhone = "1" + (Get-Random -Minimum 3000000000 -Maximum 3999999999)
$testData = @{
    phone = $randomPhone
    password = "test123456"
    username = "testuser"
    email = "test@example.com"
    agreedTerms = $true
    agreedPrivacy = $true
} | ConvertTo-Json

Write-Host "  测试数据: 手机号=$randomPhone" -ForegroundColor Gray

try {
    # 通过 Gateway 测试（如果 Gateway 运行）
    $gatewayRunning = netstat -ano | findstr ":8080" | findstr "LISTENING"
    if ($gatewayRunning) {
        $url = "http://localhost:8080/api/auth/register"
        Write-Host "  使用 Gateway: $url" -ForegroundColor Gray
    } else {
        # 直接访问 auth-service
        $url = "http://localhost:8081/api/auth/register"
        Write-Host "  直接访问 Auth-Service: $url" -ForegroundColor Gray
    }
    
    $response = Invoke-RestMethod -Uri $url -Method Post -Body $testData -ContentType "application/json" -ErrorAction Stop
    
    Write-Host "  [成功] 注册成功！" -ForegroundColor Green
    Write-Host "  响应: $($response | ConvertTo-Json -Compress)" -ForegroundColor Gray
    
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    $errorMessage = $_.Exception.Message
    
    if ($statusCode -eq 400) {
        Write-Host "  [失败] 注册失败：手机号可能已存在" -ForegroundColor Yellow
        Write-Host "  错误: $errorMessage" -ForegroundColor Gray
    } elseif ($statusCode -eq 500) {
        Write-Host "  [失败] 服务器内部错误 (500)" -ForegroundColor Red
        Write-Host "  错误: $errorMessage" -ForegroundColor Gray
        Write-Host ""
        Write-Host "  请检查:" -ForegroundColor Yellow
        Write-Host "    1. auth-service 日志是否有错误" -ForegroundColor White
        Write-Host "    2. 数据库连接是否正常" -ForegroundColor White
        Write-Host "    3. 所有必需的服务是否已启动" -ForegroundColor White
    } else {
        Write-Host "  [失败] 请求失败" -ForegroundColor Red
        Write-Host "  状态码: $statusCode" -ForegroundColor Gray
        Write-Host "  错误: $errorMessage" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步：" -ForegroundColor Yellow
Write-Host "  1. 如果 Gateway 未启动，请启动它：" -ForegroundColor White
Write-Host "     cd backend" -ForegroundColor Gray
Write-Host "     mvn -pl gateway spring-boot:run" -ForegroundColor Gray
Write-Host ""
Write-Host "  2. 在浏览器中测试注册功能：" -ForegroundColor White
Write-Host "     http://localhost:3000/register" -ForegroundColor Gray
Write-Host ""
Write-Host "  3. 注册成功后应该自动跳转到登录页面" -ForegroundColor White
