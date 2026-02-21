# 诊断测试脚本

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   转译服务诊断测试" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查端口是否被占用
Write-Host "1. 检查端口 8082..." -ForegroundColor Yellow
$port = Get-NetTCPConnection -LocalPort 8082 -ErrorAction SilentlyContinue
if ($port) {
    Write-Host "✅ 端口 8082 已被占用 (可能是服务正在运行)" -ForegroundColor Green
} else {
    Write-Host "❌ 端口 8082 未被占用 (服务可能未启动)" -ForegroundColor Red
}

Write-Host ""

# 2. 测试健康检查接口
Write-Host "2. 测试健康检查接口..." -ForegroundColor Yellow
try {
    $health = Invoke-WebRequest -Uri "http://localhost:8082/actuator/health" -Method GET -TimeoutSec 5 -UseBasicParsing
    Write-Host "✅ 健康检查成功 (状态码: $($health.StatusCode))" -ForegroundColor Green
    Write-Host "   响应: $($health.Content)" -ForegroundColor White
} catch {
    Write-Host "❌ 健康检查失败" -ForegroundColor Red
    Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor Yellow
    if ($_.Exception.Response) {
        Write-Host "   状态码: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Yellow
    }
}

Write-Host ""

# 3. 测试转译接口（带详细错误捕获）
Write-Host "3. 测试转译接口..." -ForegroundColor Yellow

$requestBody = @{
    sourceText = "这是一款高品质的产品"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
} | ConvertTo-Json

Write-Host "请求 URL: http://localhost:8082/translation/translate" -ForegroundColor Cyan
Write-Host "请求体: $requestBody" -ForegroundColor Cyan
Write-Host ""

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
        -Method POST `
        -ContentType "application/json" `
        -Body $requestBody `
        -ErrorAction Stop

    Write-Host "✅ 转译成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "响应数据:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 10
    
} catch {
    Write-Host "❌ 转译失败！" -ForegroundColor Red
    Write-Host ""
    Write-Host "错误详情:" -ForegroundColor Yellow
    Write-Host "  错误类型: $($_.Exception.GetType().FullName)" -ForegroundColor White
    Write-Host "  错误消息: $($_.Exception.Message)" -ForegroundColor White
    
    # 尝试获取 HTTP 响应
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  HTTP 状态码: $statusCode" -ForegroundColor White
        
        try {
            $stream = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $responseBody = $reader.ReadToEnd()
            $reader.Close()
            $stream.Close()
            
            Write-Host ""
            Write-Host "服务器响应内容:" -ForegroundColor Yellow
            Write-Host $responseBody -ForegroundColor Red
        } catch {
            Write-Host "  无法读取响应内容" -ForegroundColor Yellow
        }
    }
    
    Write-Host ""
    Write-Host "可能的原因:" -ForegroundColor Yellow
    Write-Host "1. 服务未启动 - 运行: cd backend && mvn -pl translation-service spring-boot:run" -ForegroundColor White
    Write-Host "2. DeepSeek API Key 未配置或无效" -ForegroundColor White
    Write-Host "3. 数据库连接失败" -ForegroundColor White
    Write-Host "4. 服务启动过程中出现错误" -ForegroundColor White
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "诊断完成" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
