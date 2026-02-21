# 修复 Flyway 迁移问题
Write-Host "修复 Flyway 迁移问题..." -ForegroundColor Cyan

# 连接到 MySQL 并修复 Flyway 迁移历史
Write-Host "`n[1] 连接到 MySQL 数据库..." -ForegroundColor Yellow

$mysqlCmd = @"
USE zhiyi_qianmian;

-- 查看当前迁移状态
SELECT * FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 10;

-- 如果版本 5 的迁移失败，将其标记为已修复
UPDATE flyway_schema_history 
SET success = 1 
WHERE version = '5' AND success = 0;

-- 或者删除失败的迁移记录（谨慎使用）
-- DELETE FROM flyway_schema_history WHERE version = '5' AND success = 0;
"@

Write-Host "`n[2] 执行 SQL 修复..." -ForegroundColor Yellow
Write-Host "请手动连接到 MySQL 并执行以下 SQL：" -ForegroundColor Cyan
Write-Host "`n$mysqlCmd" -ForegroundColor White

Write-Host "`n或者使用 MySQL 客户端：" -ForegroundColor Yellow
Write-Host "  mysql -h localhost -P 3307 -u root -p zhiyi_qianmian" -ForegroundColor White
Write-Host "  密码: rt10320A@" -ForegroundColor Gray

Write-Host "`n完成" -ForegroundColor Cyan
