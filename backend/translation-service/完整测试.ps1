# 完整测试脚本 - 逐步诊断

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   转译服务完整测试" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 步骤1: 检查服务是否运行
Write-Host "[1/4] 检查服务状态..." -ForegroundColor Yellow
try {
    $health = Invoke-WebRequest -Uri "http://localhost:8082/actuator/health" -Method GET -TimeoutSec 5 -UseBasicParsing
    Write-Host "✅ 服务运行正常 (HTTP $($health.StatusCode))" -ForegroundColor Green
} catch {
    Write-Host "❌ 服务未运行" -ForegroundColor Red
    Write-Host "   请先启动服务: cd backend && mvn -pl translation-service spring-boot:run" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# 步骤2: 测试简单 GET 请求
Write-Host "[2/4] 测试 GET 接口..." -ForegroundColor Yellow
try {
    $history = Invoke-RestMethod -Uri "http://localhost:8082/translation/history?page=1&size=1" -Method GET -TimeoutSec 5
    Write-Host "✅ GET 接口正常" -ForegroundColor Green
} catch {
    Write-Host "⚠️  GET 接口测试失败: $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host ""

# 步骤3: 测试 POST 请求（最小请求体）
Write-Host "[3/4] 测试 POST 接口（最小请求）..." -ForegroundColor Yellow
$minBody = @{
    sourceText = "测试"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
} | ConvertTo-Json

Write-Host "请求体: $minBody" -ForegroundColor Cyan

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
        -Method POST `
        -ContentType "application/json; charset=utf-8" `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($minBody)) `
        -TimeoutSec 30
    
    Write-Host "✅ POST 请求成功" -ForegroundColor Green
    Write-Host ""
    Write-Host "响应数据:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 10
    
} catch {
    Write-Host "❌ POST 请求失败" -ForegroundColor Red
    Write-Host ""
    Write-Host "错误详情:" -ForegroundColor Yellow
    Write-Host "  类型: $($_.Exception.GetType().Name)" -ForegroundColor White
    Write-Host "  消息: $($_.Exception.Message)" -ForegroundColor White
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  HTTP 状态码: $statusCode" -ForegroundColor White
        
        try {
            $stream = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream, [System.Text.Encoding]::UTF8)
            $errorBody = $reader.ReadToEnd()
            $reader.Close()
            $stream.Close()
            
            Write-Host ""
            Write-Host "错误响应内容:" -ForegroundColor Yellow
            Write-Host $errorBody -ForegroundColor Red
            
            # 尝试解析 JSON
            try {
                $errorJson = $errorBody | ConvertFrom-Json
                Write-Host ""
                Write-Host "解析后的错误信息:" -ForegroundColor Yellow
                $errorJson | ConvertTo-Json -Depth 10
            } catch {
                Write-Host "响应不是 JSON 格式" -ForegroundColor Yellow
            }
        } catch {
            Write-Host "  无法读取响应内容" -ForegroundColor Yellow
        }
    }
    
    Write-Host ""
    Write-Host "可能的原因:" -ForegroundColor Yellow
    Write-Host "1. DeepSeek API Key 未配置或无效" -ForegroundColor White
    Write-Host "2. 数据库连接失败" -ForegroundColor White
    Write-Host "3. 服务内部处理错误（查看服务启动日志）" -ForegroundColor White
    Write-Host "4. 请求格式不正确" -ForegroundColor White
}

Write-Host ""

# 步骤4: 测试完整请求
Write-Host "[4/4] 测试完整转译请求..." -ForegroundColor Yellow
$fullBody = @{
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
        -ContentType "application/json; charset=utf-8" `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($fullBody)) `
        -TimeoutSec 60
    
    Write-Host "✅ 完整转译成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "转译结果:" -ForegroundColor Cyan
    Write-Host "  原文: $($response.data.sourceText)" -ForegroundColor White
    Write-Host "  译文: $($response.data.translatedText)" -ForegroundColor Green
    Write-Host "  耗时: $($response.data.duration)ms" -ForegroundColor Yellow
    
} catch {
    Write-Host "❌ 完整转译失败: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "测试完成" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
