# 修复 Flyway 失败的迁移
Write-Host "修复 Flyway 失败的迁移..." -ForegroundColor Cyan
Write-Host ""

# 数据库连接信息
$dbHost = "localhost"
$dbPort = "3307"
$dbName = "zhiyi_qianmian"
$dbUser = "root"
$dbPassword = "rt10320A@"

Write-Host "[1] 连接数据库..." -ForegroundColor Yellow

# 构建连接字符串
$connectionString = "Server=$dbHost;Port=$dbPort;Database=$dbName;Uid=$dbUser;Pwd=$dbPassword;"

try {
    # 尝试使用 MySQL .NET Connector
    Add-Type -Path "C:\Program Files (x86)\MySQL\MySQL Connector Net 8.0.33\Assemblies\v4.5.2\MySql.Data.dll" -ErrorAction SilentlyContinue
    
    $connection = New-Object MySql.Data.MySqlClient.MySqlConnection($connectionString)
    $connection.Open()
    Write-Host "[OK] 数据库连接成功" -ForegroundColor Green
    
    # 检查 flyway_schema_history 表
    Write-Host ""
    Write-Host "[2] 检查失败的迁移..." -ForegroundColor Yellow
    
    $checkQuery = "SELECT * FROM flyway_schema_history WHERE success = 0 ORDER BY installed_rank DESC LIMIT 5"
    $command = New-Object MySql.Data.MySqlClient.MySqlCommand($checkQuery, $connection)
    $reader = $command.ExecuteReader()
    
    $failedMigrations = @()
    while ($reader.Read()) {
        $failedMigrations += @{
            installed_rank = $reader["installed_rank"]
            version = $reader["version"]
            description = $reader["description"]
            type = $reader["type"]
            script = $reader["script"]
        }
    }
    $reader.Close()
    
    if ($failedMigrations.Count -gt 0) {
        Write-Host "[发现] 以下迁移失败：" -ForegroundColor Yellow
        foreach ($migration in $failedMigrations) {
            Write-Host "  版本: $($migration.version) - $($migration.description)" -ForegroundColor Red
        }
        
        Write-Host ""
        Write-Host "[3] 修复失败的迁移..." -ForegroundColor Yellow
        
        # 删除失败的迁移记录
        foreach ($migration in $failedMigrations) {
            $deleteQuery = "DELETE FROM flyway_schema_history WHERE installed_rank = $($migration.installed_rank)"
            $deleteCommand = New-Object MySql.Data.MySqlClient.MySqlCommand($deleteQuery, $connection)
            $deleteCommand.ExecuteNonQuery() | Out-Null
            Write-Host "  [已删除] 版本 $($migration.version) 的失败记录" -ForegroundColor Green
        }
        
        Write-Host ""
        Write-Host "[成功] 失败的迁移记录已清理" -ForegroundColor Green
        Write-Host "  现在可以重新启动 auth-service，Flyway 会重新执行这些迁移" -ForegroundColor Yellow
    } else {
        Write-Host "[OK] 没有发现失败的迁移" -ForegroundColor Green
    }
    
    $connection.Close()
    
} catch {
    Write-Host "[错误] 无法连接数据库或执行修复" -ForegroundColor Red
    Write-Host "  错误: $($_.Exception.Message)" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "请手动执行以下 SQL 来修复：" -ForegroundColor Cyan
    Write-Host "  DELETE FROM flyway_schema_history WHERE success = 0;" -ForegroundColor White
    Write-Host ""
    Write-Host "或者使用 MySQL 客户端执行：" -ForegroundColor Cyan
    Write-Host "  mysql -h localhost -P 3307 -u root -p zhiyi_qianmian" -ForegroundColor White
    Write-Host "  DELETE FROM flyway_schema_history WHERE success = 0;" -ForegroundColor White
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
