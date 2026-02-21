# 检查 auth-service 依赖服务是否运行
Write-Host "=== 检查依赖服务状态 ===" -ForegroundColor Cyan

# 1. 检查 MySQL
Write-Host "`n[1] 检查 MySQL (localhost:3306)..." -ForegroundColor Yellow
$mysql = Test-NetConnection -ComputerName localhost -Port 3306 -WarningAction SilentlyContinue
if ($mysql.TcpTestSucceeded) {
    Write-Host "  ✓ MySQL 正在运行" -ForegroundColor Green
} else {
    Write-Host "  ✗ MySQL 未运行或无法连接" -ForegroundColor Red
    Write-Host "    请确保 MySQL 服务已启动" -ForegroundColor Yellow
}

# 2. 检查 Redis
Write-Host "`n[2] 检查 Redis (localhost:6379)..." -ForegroundColor Yellow
$redis = Test-NetConnection -ComputerName localhost -Port 6379 -WarningAction SilentlyContinue
if ($redis.TcpTestSucceeded) {
    Write-Host "  ✓ Redis 正在运行" -ForegroundColor Green
} else {
    Write-Host "  ✗ Redis 未运行或无法连接" -ForegroundColor Red
    Write-Host "    提示: 如果暂时不需要 Redis，可以在 application.yml 中注释掉 Redis 配置" -ForegroundColor Yellow
}

# 3. 检查 Nacos
Write-Host "`n[3] 检查 Nacos (localhost:8848)..." -ForegroundColor Yellow
$nacos = Test-NetConnection -ComputerName localhost -Port 8848 -WarningAction SilentlyContinue
if ($nacos.TcpTestSucceeded) {
    Write-Host "  ✓ Nacos 正在运行" -ForegroundColor Green
} else {
    Write-Host "  ✗ Nacos 未运行或无法连接" -ForegroundColor Red
    Write-Host "    提示: 如果暂时不需要 Nacos，可以在启动时禁用服务发现" -ForegroundColor Yellow
}

# 4. 检查数据库是否存在
Write-Host "`n[4] 检查数据库 zhiyi_qianmian..." -ForegroundColor Yellow
Write-Host "    请手动在 Navicat 或 MySQL 客户端中检查数据库是否存在" -ForegroundColor Yellow
Write-Host "    如果不存在，请执行: CREATE DATABASE zhiyi_qianmian CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" -ForegroundColor Cyan

Write-Host "`n=== 检查完成 ===" -ForegroundColor Cyan
