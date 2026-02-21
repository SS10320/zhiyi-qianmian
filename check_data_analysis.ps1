# 数据检测脚本：检查 data_analysis_result 表的数据

Write-Host "=== 检查 data_analysis_result 表数据 ===" -ForegroundColor Green

# 1. 检查表是否存在
Write-Host "`n1. 检查表结构..." -ForegroundColor Yellow
docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "DESCRIBE data_analysis_result;" 2>$null

# 2. 检查数据总数
Write-Host "`n2. 检查数据总数..." -ForegroundColor Yellow
$count = docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT COUNT(*) as count FROM data_analysis_result;" 2>$null | Select-String -Pattern "\d+" | ForEach-Object { $_.Matches.Value }
Write-Host "data_analysis_result 表共有 $count 条数据" -ForegroundColor $(if ($count -eq "0") { "Red" } else { "Green" })

# 3. 如果有数据，显示最新几条
if ($count -ne "0" -and $count -ne $null) {
    Write-Host "`n3. 最新数据预览..." -ForegroundColor Yellow
    docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT id, query_id, query_type, LEFT(insights, 80) as insights_preview, created_at FROM data_analysis_result ORDER BY created_at DESC LIMIT 5;" 2>$null
}

# 4. 检查 product_sales 表（数据源）
Write-Host "`n4. 检查数据源 product_sales 表..." -ForegroundColor Yellow
$salesCount = docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT COUNT(*) as count FROM product_sales;" 2>$null | Select-String -Pattern "\d+" | ForEach-Object { $_.Matches.Value }
Write-Host "product_sales 表共有 $salesCount 条数据" -ForegroundColor $(if ($salesCount -eq "0") { "Red" } else { "Green" })

if ($salesCount -ne "0" -and $salesCount -ne $null) {
    Write-Host "`n商品列表：" -ForegroundColor Yellow
    docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT DISTINCT product_id FROM product_sales;" 2>$null
    
    Write-Host "`n最近30天有数据的商品：" -ForegroundColor Yellow
    docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT DISTINCT product_id FROM product_sales WHERE date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY);" 2>$null
}

# 5. 检查 raw_data JSON 字段（如果有数据）
if ($count -ne "0" -and $count -ne $null) {
    Write-Host "`n5. 检查 raw_data JSON 字段..." -ForegroundColor Yellow
    docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT id, JSON_EXTRACT(raw_data, '$.query_product_id') as product_id, JSON_EXTRACT(raw_data, '$.time_range') as time_range FROM data_analysis_result ORDER BY created_at DESC LIMIT 3;" 2>$null
}

# 6. 检查 insights 字段长度（判断是否有内容）
if ($count -ne "0" -and $count -ne $null) {
    Write-Host "`n6. 检查 insights 字段..." -ForegroundColor Yellow
    docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT id, LENGTH(insights) as insights_length, LEFT(insights, 100) as insights_preview FROM data_analysis_result ORDER BY created_at DESC LIMIT 3;" 2>$null
}

Write-Host "`n=== 检查完成 ===" -ForegroundColor Green

# 7. 如果数据为空，给出建议
if ($count -eq "0" -or $count -eq $null) {
    Write-Host "`n提示：" -ForegroundColor Yellow
    Write-Host "- 如果 product_sales 有数据但 data_analysis_result 为空，可能是：" -ForegroundColor Yellow
    Write-Host "  1. DeepSeek API Key 未配置或调用失败" -ForegroundColor White
    Write-Host "  2. SQL 插入语句执行失败（检查后端日志）" -ForegroundColor White
    Write-Host "  3. 商品数据不在最近30天内" -ForegroundColor White
    Write-Host "`n建议：" -ForegroundColor Yellow
    Write-Host "- 检查后端日志中的错误信息" -ForegroundColor White
    Write-Host "- 确认 application.yml 中 data-analysis.deepseek.api-key 已配置" -ForegroundColor White
    Write-Host "- 重新运行趋势分析接口：Invoke-WebRequest -Uri 'http://localhost:8084/api/translation/trend-analysis/run-once' -Method POST" -ForegroundColor White
}
