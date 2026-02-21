# 快速修复品牌分析数据库表问题脚本 (Quick Fix Brand Analysis Table Script)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复品牌分析数据库表问题" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "问题: brand_registration 表不存在" -ForegroundColor Yellow
Write-Host ""

Write-Host "解决方案:" -ForegroundColor Cyan
Write-Host "1. 重启 translation-service（推荐）" -ForegroundColor Yellow
Write-Host "2. 手动执行 SQL 创建表" -ForegroundColor Yellow
Write-Host ""

Write-Host "方案 1: 重启 translation-service" -ForegroundColor Green
Write-Host "  cd backend" -ForegroundColor Gray
Write-Host "  mvn -pl translation-service spring-boot:run" -ForegroundColor Gray
Write-Host ""

Write-Host "方案 2: 手动执行 SQL" -ForegroundColor Green
Write-Host "  1. 连接到 MySQL (端口 3307)" -ForegroundColor Gray
Write-Host "  2. 执行 SQL 文件: backend\translation-service\手动创建表.sql" -ForegroundColor Gray
Write-Host "  或者直接执行以下 SQL:" -ForegroundColor Gray
Write-Host ""
Write-Host "  USE zhiyi_qianmian;" -ForegroundColor White
Write-Host "  CREATE TABLE IF NOT EXISTS brand_registration (...);" -ForegroundColor White
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "SQL 文件位置: backend\translation-service\手动创建表.sql" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
