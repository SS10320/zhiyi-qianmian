# 详细测试脚本 - 包含错误处理

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   DeepSeek V3.2 转译功能测试" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查服务健康状态
Write-Host "1. 检查服务状态..." -ForegroundColor Yellow
try {
    $health = Invoke-WebRequest -Uri "http://localhost:8082/actuator/health" -Method GET -TimeoutSec 5 -UseBasicParsing
    Write-Host "✅ 服务运行正常 (状态码: $($health.StatusCode))" -ForegroundColor Green
} catch {
    Write-Host "❌ 服务未运行或未启动完成" -ForegroundColor Red
    Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "请先启动服务:" -ForegroundColor Yellow
    Write-Host "   cd backend" -ForegroundColor White
    Write-Host "   mvn -pl translation-service spring-boot:run" -ForegroundColor White
    exit 1
}

Write-Host ""

# 2. 测试转译接口
Write-Host "2. 测试转译接口..." -ForegroundColor Yellow

$requestBody = @{
    sourceText = "这是一款高品质的产品，采用先进技术制造，适合日常使用。"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
    category = "electronics"
    targetMarket = "US"
    brandStyle = "value-oriented"
} | ConvertTo-Json -Depth 10

Write-Host "请求内容:" -ForegroundColor Cyan
Write-Host $requestBody
Write-Host ""

try {
    Write-Host "发送请求到: http://localhost:8082/translation/translate" -ForegroundColor Cyan
    
    $response = Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
        -Method POST `
        -ContentType "application/json" `
        -Body $requestBody `
        -ErrorAction Stop

    Write-Host ""
    Write-Host "✅ 转译成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "转译结果:" -ForegroundColor Cyan
    Write-Host "  原文: $($response.data.sourceText)" -ForegroundColor White
    Write-Host "  译文: $($response.data.translatedText)" -ForegroundColor Green
    Write-Host "  耗时: $($response.data.duration)ms" -ForegroundColor Yellow
    Write-Host "  状态: $($response.data.status)" -ForegroundColor Yellow
    
    Write-Host ""
    Write-Host "完整响应:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 10
    
} catch {
    Write-Host ""
    Write-Host "❌ 转译失败！" -ForegroundColor Red
    Write-Host "错误类型: $($_.Exception.GetType().Name)" -ForegroundColor Yellow
    Write-Host "错误信息: $($_.Exception.Message)" -ForegroundColor Red
    
    # 尝试获取详细错误信息
    if ($_.Exception.Response) {
        try {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $responseBody = $reader.ReadToEnd()
            Write-Host ""
            Write-Host "服务器响应:" -ForegroundColor Yellow
            Write-Host $responseBody -ForegroundColor Red
        } catch {
            Write-Host "无法读取响应内容" -ForegroundColor Yellow
        }
    }
    
    Write-Host ""
    Write-Host "故障排查建议:" -ForegroundColor Yellow
    Write-Host "1. 检查 DeepSeek API Key 是否配置" -ForegroundColor White
    Write-Host "   环境变量: `$env:DEEPSEEK_API_KEY" -ForegroundColor White
    Write-Host "   配置文件: application.yml 中的 deepseek.api-key" -ForegroundColor White
    Write-Host "2. 检查服务日志，查看详细错误信息" -ForegroundColor White
    Write-Host "3. 确认 API Key 有效且有余额" -ForegroundColor White
    Write-Host "4. 检查网络连接" -ForegroundColor White
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
