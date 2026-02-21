# 清理 Flyway 失败的迁移记录
Write-Host "清理 Flyway 失败的迁移记录..." -ForegroundColor Cyan
Write-Host ""

# 使用 MySQL 命令行工具
$mysqlPath = "mysql"
$dbHost = "localhost"
$dbPort = "3307"
$dbName = "zhiyi_qianmian"
$dbUser = "root"
$dbPassword = "rt10320A@"

Write-Host "[1] 连接数据库并查看失败的迁移..." -ForegroundColor Yellow

# 构建 SQL 命令
$sqlCommands = @"
-- 查看失败的迁移
SELECT installed_rank, version, description, type, script, success, installed_on 
FROM flyway_schema_history 
WHERE success = 0 
ORDER BY installed_rank DESC;
"@

# 执行查询
$sqlCommands | & $mysqlPath -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName 2>&1

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[错误] 无法连接数据库" -ForegroundColor Red
    Write-Host "请手动执行以下 SQL：" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "mysql -h $dbHost -P $dbPort -u $dbUser -p $dbName" -ForegroundColor White
    Write-Host ""
    Write-Host "然后执行：" -ForegroundColor Yellow
    Write-Host "DELETE FROM flyway_schema_history WHERE success = 0;" -ForegroundColor White
    Write-Host "或者只删除版本 5：" -ForegroundColor Yellow
    Write-Host "DELETE FROM flyway_schema_history WHERE version = '5' AND success = 0;" -ForegroundColor White
    exit 1
}

Write-Host ""
Write-Host "[2] 删除失败的迁移记录（版本 5）..." -ForegroundColor Yellow

$deleteSql = "DELETE FROM flyway_schema_history WHERE version = '5' AND success = 0;"
$deleteSql | & $mysqlPath -h $dbHost -P $dbPort -u $dbUser -p$dbPassword $dbName 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "[成功] 失败的迁移记录已清理" -ForegroundColor Green
    Write-Host ""
    Write-Host "现在可以重新启动 auth-service：" -ForegroundColor Cyan
    Write-Host "  cd backend" -ForegroundColor White
    Write-Host "  mvn -pl auth-service spring-boot:run" -ForegroundColor White
} else {
    Write-Host "[错误] 删除失败" -ForegroundColor Red
    Write-Host "请手动执行 SQL：" -ForegroundColor Yellow
    Write-Host "  DELETE FROM flyway_schema_history WHERE version = '5' AND success = 0;" -ForegroundColor White
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
