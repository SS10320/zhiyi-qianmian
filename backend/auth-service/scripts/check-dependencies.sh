#!/bin/bash
# 检查 auth-service 依赖服务是否运行

echo "=== 检查依赖服务状态 ==="

# 1. 检查 MySQL
echo ""
echo "[1] 检查 MySQL (localhost:3306)..."
if nc -z localhost 3306 2>/dev/null; then
    echo "  ✓ MySQL 正在运行"
else
    echo "  ✗ MySQL 未运行或无法连接"
    echo "    请确保 MySQL 服务已启动"
fi

# 2. 检查 Redis
echo ""
echo "[2] 检查 Redis (localhost:6379)..."
if nc -z localhost 6379 2>/dev/null; then
    echo "  ✓ Redis 正在运行"
else
    echo "  ✗ Redis 未运行或无法连接"
    echo "    提示: 如果暂时不需要 Redis，可以在 application.yml 中注释掉 Redis 配置"
fi

# 3. 检查 Nacos
echo ""
echo "[3] 检查 Nacos (localhost:8848)..."
if nc -z localhost 8848 2>/dev/null; then
    echo "  ✓ Nacos 正在运行"
else
    echo "  ✗ Nacos 未运行或无法连接"
    echo "    提示: 如果暂时不需要 Nacos，可以在启动时禁用服务发现"
fi

# 4. 检查数据库是否存在
echo ""
echo "[4] 检查数据库 zhiyi_qianmian..."
echo "    请手动在 MySQL 客户端中检查数据库是否存在"
echo "    如果不存在，请执行: CREATE DATABASE zhiyi_qianmian CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

echo ""
echo "=== 检查完成 ==="
