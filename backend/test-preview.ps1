# 测试品牌预览功能

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试品牌预览功能" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$jsonBody = '{"name":"测试品牌","industry":"电商","styleType":"性价比导向型"}'

Write-Host "请求参数:" -ForegroundColor Yellow
Write-Host $jsonBody
Write-Host ""

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8083/api/brand/generate-preview" `
        -Method POST `
        -ContentType "application/json; charset=utf-8" `
        -Body $jsonBody
    
    Write-Host "✅ 测试成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "响应结果:" -ForegroundColor Yellow
    $response | ConvertTo-Json -Depth 10
    
    if ($response.code -eq 200 -and $response.data -ne $null) {
        Write-Host ""
        Write-Host "✅ 预览功能正常工作！" -ForegroundColor Green
        if ($response.data.brandInfo) {
            Write-Host "品牌名称: $($response.data.brandInfo.name)" -ForegroundColor Cyan
        }
        if ($response.data.styleProfile) {
            Write-Host "风格类型: $($response.data.styleProfile.styleType)" -ForegroundColor Cyan
        }
    } else {
        Write-Host ""
        Write-Host "⚠️  返回数据为空，可能需要重启服务" -ForegroundColor Yellow
    }
} catch {
    Write-Host "❌ 错误: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.ErrorDetails) {
        Write-Host "错误详情: $($_.ErrorDetails.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
