# 数据同步脚本：从本地MySQL（3307）同步到Docker MySQL（3306）

Write-Host "开始同步 data_analysis_result 表数据..." -ForegroundColor Green

# 1. 检查本地MySQL（3307）是否有数据
Write-Host "`n检查本地MySQL（3307）数据..." -ForegroundColor Yellow
$localCount = mysql -h localhost -P 3307 -uroot -prt10320A@ -D zhiyi_qianmian -e "SELECT COUNT(*) as count FROM data_analysis_result;" 2>$null | Select-String -Pattern "\d+" | ForEach-Object { $_.Matches.Value }

if ([string]::IsNullOrEmpty($localCount) -or $localCount -eq "0") {
    Write-Host "本地MySQL（3307）没有数据，跳过同步。" -ForegroundColor Red
    Write-Host "提示：请确认后端服务连接的数据库是否正确，或者重新运行趋势分析接口。" -ForegroundColor Yellow
    exit 1
}

Write-Host "本地MySQL（3307）有 $localCount 条数据" -ForegroundColor Green

# 2. 导出本地MySQL数据到临时文件
Write-Host "`n导出本地MySQL数据..." -ForegroundColor Yellow
$exportFile = "data_analysis_result_export.sql"
mysql -h localhost -P 3307 -uroot -prt10320A@ -D zhiyi_qianmian -e "SELECT * FROM data_analysis_result;" 2>$null | Out-File -FilePath $exportFile -Encoding UTF8

if (-not (Test-Path $exportFile)) {
    Write-Host "导出失败！" -ForegroundColor Red
    exit 1
}

Write-Host "数据已导出到 $exportFile" -ForegroundColor Green

# 3. 导入到Docker MySQL（3306）
Write-Host "`n导入到Docker MySQL（3306）..." -ForegroundColor Yellow

# 先清空Docker MySQL中的旧数据（可选）
docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "TRUNCATE TABLE data_analysis_result;" 2>$null

# 导入数据（这里需要根据实际导出的格式调整）
# 注意：mysql导出的是表格格式，需要转换为INSERT语句
# 这里简化处理，直接使用mysqldump导出INSERT语句

Write-Host "使用mysqldump导出INSERT语句..." -ForegroundColor Yellow
mysqldump -h localhost -P 3307 -uroot -prt10320A@ zhiyi_qianmian data_analysis_result --no-create-info --skip-add-locks --skip-disable-keys --skip-tz-utc > data_analysis_result_insert.sql 2>$null

if (Test-Path "data_analysis_result_insert.sql") {
    Write-Host "导入INSERT语句到Docker MySQL..." -ForegroundColor Yellow
    Get-Content "data_analysis_result_insert.sql" | docker exec -i mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian 2>$null
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "`n同步完成！" -ForegroundColor Green
        
        # 验证Docker MySQL中的数据
        $dockerCount = docker exec mysql-server mysql -uroot -prt10320A@ zhiyi_qianmian -e "SELECT COUNT(*) FROM data_analysis_result;" 2>$null | Select-String -Pattern "\d+" | ForEach-Object { $_.Matches.Value }
        Write-Host "Docker MySQL（3306）现在有 $dockerCount 条数据" -ForegroundColor Green
    } else {
        Write-Host "导入失败！" -ForegroundColor Red
    }
} else {
    Write-Host "mysqldump导出失败，尝试直接查询并插入..." -ForegroundColor Yellow
    
    # 备用方案：直接查询并插入
    # 这里需要手动处理，因为JSON字段需要特殊处理
    Write-Host "请手动检查数据并导入，或使用Metabase直接连接本地MySQL（3307）" -ForegroundColor Yellow
}

# 清理临时文件
Remove-Item $exportFile -ErrorAction SilentlyContinue
Remove-Item "data_analysis_result_insert.sql" -ErrorAction SilentlyContinue

Write-Host "`n完成！" -ForegroundColor Green
