# 快速检测 data_analysis_result 表数据

Write-Host "`n=== 快速检测 data_analysis_result 表 ===" -ForegroundColor Cyan

# 1. 数据总数
Write-Host "`n[1] 数据总数：" -ForegroundColor Yellow
docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT COUNT(*) as count FROM data_analysis_result;" 2>$null

# 2. 最新3条记录（如果有）
Write-Host "`n[2] 最新记录（如果有）：" -ForegroundColor Yellow
docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT id, query_id, query_type, LEFT(insights, 60) as insights_preview, created_at FROM data_analysis_result ORDER BY created_at DESC LIMIT 3;" 2>$null

# 3. 数据源检查
Write-Host "`n[3] 数据源 product_sales：" -ForegroundColor Yellow
docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT COUNT(*) as count, COUNT(DISTINCT product_id) as product_count FROM product_sales;" 2>$null

# 4. 从 raw_data JSON 中提取商品ID（如果有数据）
Write-Host "`n[4] 已分析的商品（从 raw_data 提取）：" -ForegroundColor Yellow
docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT id, JSON_EXTRACT(raw_data, '$.query_product_id') as product_id, created_at FROM data_analysis_result ORDER BY created_at DESC LIMIT 5;" 2>$null

Write-Host "`n=== 检测完成 ===" -ForegroundColor Cyan
Write-Host "`n提示：如果数据为空，请检查后端日志中的错误信息" -ForegroundColor Yellow
