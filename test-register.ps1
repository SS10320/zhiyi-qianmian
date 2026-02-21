# 测试注册功能
Write-Host "测试注册功能..." -ForegroundColor Cyan
Write-Host ""

# 生成随机手机号（避免重复注册）
$randomSuffix = Get-Random -Minimum 1000 -Maximum 9999
$testPhone = "1380000$randomSuffix"

Write-Host "[测试] 使用测试手机号: $testPhone" -ForegroundColor Yellow
Write-Host ""

# 测试数据
$registerData = @{
    phone = $testPhone
    password = "123456"
    username = "测试用户$randomSuffix"
    email = "test$randomSuffix@example.com"
    agreedTerms = $true
    agreedPrivacy = $true
} | ConvertTo-Json

Write-Host "[1] 测试注册接口..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" `
        -Method POST `
        -ContentType "application/json" `
        -Body $registerData `
        -ErrorAction Stop
    
    if ($response.code -eq 200) {
        Write-Host "[成功] 注册成功！" -ForegroundColor Green
        Write-Host "  响应: $($response | ConvertTo-Json -Compress)" -ForegroundColor Gray
        Write-Host ""
        
        # 测试登录验证注册是否真的成功
        Write-Host "[2] 验证注册结果 - 测试登录..." -ForegroundColor Yellow
        $loginData = @{
            phone = $testPhone
            password = "123456"
        } | ConvertTo-Json
        
        try {
            $loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" `
                -Method POST `
                -ContentType "application/json" `
                -Body $loginData `
                -ErrorAction Stop
            
            if ($loginResponse.code -eq 200 -and $loginResponse.data.token) {
                Write-Host "[成功] 登录成功，注册验证通过！" -ForegroundColor Green
                Write-Host "  Token: $($loginResponse.data.token.Substring(0, 20))..." -ForegroundColor Gray
                Write-Host "  用户ID: $($loginResponse.data.userId)" -ForegroundColor Gray
                Write-Host "  手机号: $($loginResponse.data.phone)" -ForegroundColor Gray
            } else {
                Write-Host "[警告] 登录失败，但注册可能已成功" -ForegroundColor Yellow
            }
        } catch {
            Write-Host "[错误] 登录测试失败: $($_.Exception.Message)" -ForegroundColor Red
            if ($_.Exception.Response) {
                $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
                $responseBody = $reader.ReadToEnd()
                Write-Host "  响应: $responseBody" -ForegroundColor Gray
            }
        }
    } else {
        Write-Host "[失败] 注册失败: $($response.message)" -ForegroundColor Red
    }
} catch {
    Write-Host "[错误] 注册请求失败: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "  响应: $responseBody" -ForegroundColor Gray
        
        # 尝试解析 JSON 响应
        try {
            $errorObj = $responseBody | ConvertFrom-Json
            if ($errorObj.message) {
                Write-Host "  错误信息: $($errorObj.message)" -ForegroundColor Yellow
            }
        } catch {
            Write-Host "  原始响应: $responseBody" -ForegroundColor Gray
        }
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
