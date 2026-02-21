#!/bin/bash

# Metabase 启动脚本 (Linux/Mac)
# 用于快速启动 Metabase Docker 容器

echo "========================================"
echo "   Metabase 数据可视化工具启动脚本"
echo "========================================"
echo ""

# 检查 Docker 是否运行
if ! docker ps > /dev/null 2>&1; then
    echo "✗ Docker 未运行，请先启动 Docker"
    exit 1
fi

echo "✓ Docker 正在运行"

# 检查是否已有 Metabase 容器
if docker ps -a --format "{{.Names}}" | grep -q "^metabase$"; then
    echo "发现已存在的 Metabase 容器"
    if docker ps --format "{{.Names}}" | grep -q "^metabase$"; then
        echo "Metabase 已在运行中"
        echo ""
        echo "访问地址: http://localhost:3000"
        echo "查看日志: docker logs -f metabase"
        echo "停止服务: docker stop metabase"
        exit 0
    else
        echo "启动已存在的容器..."
        docker start metabase
        sleep 3
    fi
else
    echo "创建新的 Metabase 容器..."
    echo ""
    
    # 检测宿主机 IP（Linux/Mac）
    HOST_IP=$(hostname -I | awk '{print $1}')
    if [ -z "$HOST_IP" ]; then
        HOST_IP="172.17.0.1"
    fi
    
    echo "使用数据库主机: $HOST_IP"
    
    docker run -d \
      -p 3000:3000 \
      -e "MB_DB_TYPE=mysql" \
      -e "MB_DB_DBNAME=zhiyi_qianmian" \
      -e "MB_DB_PORT=3307" \
      -e "MB_DB_USER=root" \
      -e "MB_DB_PASS=rt10320A@" \
      -e "MB_DB_HOST=$HOST_IP" \
      --name metabase \
      --restart unless-stopped \
      metabase/metabase:latest
    
    if [ $? -eq 0 ]; then
        echo "✓ Metabase 容器创建成功"
    else
        echo "✗ Metabase 容器创建失败"
        exit 1
    fi
fi

echo ""
echo "等待 Metabase 启动（首次启动可能需要 1-2 分钟）..."

# 等待服务启动
max_attempts=60
attempt=0
started=false

while [ $attempt -lt $max_attempts ]; do
    sleep 2
    attempt=$((attempt + 1))
    
    if curl -s http://localhost:3000/api/health > /dev/null 2>&1; then
        started=true
        break
    fi
    
    if [ $((attempt % 10)) -eq 0 ]; then
        echo "  已等待 ${attempt} 秒..."
    fi
done

echo ""
if [ "$started" = true ]; then
    echo "========================================"
    echo "   ✓ Metabase 启动成功！"
    echo "========================================"
    echo ""
    echo "访问地址: http://localhost:3000"
    echo ""
    echo "常用命令："
    echo "  查看日志: docker logs -f metabase"
    echo "  停止服务: docker stop metabase"
    echo "  重启服务: docker restart metabase"
    echo "  删除容器: docker stop metabase && docker rm metabase"
    echo ""
    
    # 询问是否打开浏览器
    read -p "是否在浏览器中打开 Metabase？(Y/N): " open_browser
    if [ "$open_browser" = "Y" ] || [ "$open_browser" = "y" ]; then
        if command -v xdg-open > /dev/null; then
            xdg-open http://localhost:3000
        elif command -v open > /dev/null; then
            open http://localhost:3000
        fi
    fi
else
    echo "========================================"
    echo "   Metabase 正在启动中..."
    echo "========================================"
    echo ""
    echo "首次启动可能需要较长时间，请稍候..."
    echo "访问地址: http://localhost:3000"
    echo "查看日志: docker logs -f metabase"
    echo ""
fi
