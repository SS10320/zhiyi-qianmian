# 快速测试脚本

Write-Host "测试转译服务..." -ForegroundColor Cyan

$body = @{
    sourceText = "这是一款高品质的产品，采用先进技术制造，适合日常使用。"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
    category = "electronics"
    targetMarket = "US"
    brandStyle = "value-oriented"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
        -Method POST `
        -ContentType "application/json" `
        -Body $body
    
    Write-Host "`n✅ 转译成功！" -ForegroundColor Green
    Write-Host "原文: $($response.data.sourceText)" -ForegroundColor White
    Write-Host "译文: $($response.data.translatedText)" -ForegroundColor Green
    Write-Host "耗时: $($response.data.duration)ms" -ForegroundColor Yellow
} catch {
    Write-Host "`n❌ 转译失败: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $errorBody = $reader.ReadToEnd()
        Write-Host "错误详情: $errorBody" -ForegroundColor Red
    }
}
