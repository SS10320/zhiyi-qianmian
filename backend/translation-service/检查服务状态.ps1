# 检查服务状态和配置

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   转译服务状态检查" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查端口
Write-Host "1. 检查端口 8082..." -ForegroundColor Yellow
$port = netstat -ano | findstr ":8082"
if ($port) {
    Write-Host "✅ 端口 8082 正在监听" -ForegroundColor Green
    Write-Host $port -ForegroundColor White
} else {
    Write-Host "❌ 端口 8082 未被占用 - 服务未启动" -ForegroundColor Red
    Write-Host ""
    Write-Host "请启动服务:" -ForegroundColor Yellow
    Write-Host "  cd backend" -ForegroundColor White
    Write-Host "  mvn -pl translation-service spring-boot:run" -ForegroundColor White
    exit 1
}

Write-Host ""

# 2. 测试健康检查
Write-Host "2. 测试健康检查接口..." -ForegroundColor Yellow
try {
    $health = Invoke-WebRequest -Uri "http://localhost:8082/actuator/health" -Method GET -TimeoutSec 3 -UseBasicParsing
    Write-Host "✅ 健康检查成功" -ForegroundColor Green
    Write-Host "   状态码: $($health.StatusCode)" -ForegroundColor White
    Write-Host "   响应: $($health.Content)" -ForegroundColor White
} catch {
    Write-Host "❌ 健康检查失败" -ForegroundColor Red
    Write-Host "   错误: $($_.Exception.Message)" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "可能原因:" -ForegroundColor Yellow
    Write-Host "  - 服务正在启动中，请稍等片刻" -ForegroundColor White
    Write-Host "  - 服务启动失败，请查看启动日志" -ForegroundColor White
    exit 1
}

Write-Host ""

# 3. 检查 API Key 配置
Write-Host "3. 检查 API Key 配置..." -ForegroundColor Yellow
$configFile = "src\main\resources\application.yml"
if (Test-Path $configFile) {
    $content = Get-Content $configFile -Raw
    if ($content -match "api-key:\s*(.+)") {
        $apiKey = $matches[1].Trim()
        if ($apiKey -match "sk-") {
            Write-Host "✅ API Key 已配置" -ForegroundColor Green
            Write-Host "   格式: $($apiKey.Substring(0, [Math]::Min(20, $apiKey.Length)))..." -ForegroundColor White
        } else {
            Write-Host "⚠️  API Key 格式可能不正确" -ForegroundColor Yellow
            Write-Host "   当前值: $apiKey" -ForegroundColor White
        }
    } else {
        Write-Host "❌ 未找到 API Key 配置" -ForegroundColor Red
    }
} else {
    Write-Host "⚠️  配置文件不存在: $configFile" -ForegroundColor Yellow
}

Write-Host ""

# 4. 测试转译接口
Write-Host "4. 测试转译接口..." -ForegroundColor Yellow

$body = @{
    sourceText = "这是一款高品质的产品"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
} | ConvertTo-Json

try {
    Write-Host "发送请求..." -ForegroundColor Cyan
    $response = Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
        -Method POST `
        -ContentType "application/json" `
        -Body $body `
        -TimeoutSec 30 `
        -ErrorAction Stop
    
    Write-Host ""
    Write-Host "✅ 转译成功！" -ForegroundColor Green
    Write-Host ""
    Write-Host "转译结果:" -ForegroundColor Cyan
    Write-Host "  原文: $($response.data.sourceText)" -ForegroundColor White
    Write-Host "  译文: $($response.data.translatedText)" -ForegroundColor Green
    Write-Host "  耗时: $($response.data.duration)ms" -ForegroundColor Yellow
    
} catch {
    Write-Host ""
    Write-Host "❌ 转译失败" -ForegroundColor Red
    Write-Host "错误: $($_.Exception.Message)" -ForegroundColor Yellow
    
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "HTTP 状态码: $statusCode" -ForegroundColor Yellow
        
        try {
            $stream = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $errorBody = $reader.ReadToEnd()
            $reader.Close()
            $stream.Close()
            
            Write-Host ""
            Write-Host "错误响应:" -ForegroundColor Yellow
            Write-Host $errorBody -ForegroundColor Red
        } catch {
            Write-Host "无法读取错误详情" -ForegroundColor Yellow
        }
    }
    
    Write-Host ""
    Write-Host "建议:" -ForegroundColor Yellow
    Write-Host "1. 检查服务启动日志，查看是否有错误" -ForegroundColor White
    Write-Host "2. 确认 DeepSeek API Key 配置正确" -ForegroundColor White
    Write-Host "3. 确认服务已完全启动（等待看到 'Started TranslationServiceApplication'）" -ForegroundColor White
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
