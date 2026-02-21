# 快速测试 DeepSeek 转译功能

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   DeepSeek V3.2 转译测试" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 检查服务状态
Write-Host "1. 检查服务状态..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "http://localhost:8082/actuator/health" -Method GET -ErrorAction Stop
    Write-Host "✅ 服务运行正常" -ForegroundColor Green
} catch {
    Write-Host "❌ 服务未运行，请先启动 translation-service" -ForegroundColor Red
    Write-Host "   启动命令: cd backend && mvn -pl translation-service spring-boot:run" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# 测试转译
Write-Host "2. 测试转译功能..." -ForegroundColor Yellow

$requestBody = @{
    sourceText = "这是一款高品质的产品，采用先进技术制造，适合日常使用。"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
    category = "electronics"
    targetMarket = "US"
    brandStyle = "value-oriented"
} | ConvertTo-Json

Write-Host "请求内容:" -ForegroundColor Cyan
Write-Host $requestBody
Write-Host ""

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
        -Method POST `
        -ContentType "application/json" `
        -Body $requestBody `
        -ErrorAction Stop

    Write-Host "✅ 转译成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "转译结果:" -ForegroundColor Cyan
    Write-Host "  原文: $($response.data.sourceText)" -ForegroundColor White
    Write-Host "  译文: $($response.data.translatedText)" -ForegroundColor Green
    Write-Host "  耗时: $($response.data.duration)ms" -ForegroundColor Yellow
    Write-Host "  状态: $($response.data.status)" -ForegroundColor Yellow
    
} catch {
    Write-Host "❌ 转译失败！" -ForegroundColor Red
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "响应内容: $responseBody" -ForegroundColor Red
    }
    
    Write-Host ""
    Write-Host "故障排查:" -ForegroundColor Yellow
    Write-Host "1. 检查 DeepSeek API Key 是否配置正确" -ForegroundColor White
    Write-Host "2. 检查 API Key 是否有效且有余额" -ForegroundColor White
    Write-Host "3. 检查网络连接" -ForegroundColor White
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
