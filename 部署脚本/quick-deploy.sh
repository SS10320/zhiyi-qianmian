#!/bin/bash

# 智译千面项目快速部署脚本
# 使用方法: bash quick-deploy.sh

set -e

echo "=========================================="
echo "智译千面项目部署脚本"
echo "=========================================="

# 检查是否为 root 用户
if [ "$EUID" -ne 0 ]; then 
    echo "请使用 root 用户运行此脚本"
    exit 1
fi

# 1. 更新系统
echo "1. 更新系统..."
apt update && apt upgrade -y

# 2. 安装 Docker
echo "2. 安装 Docker..."
if ! command -v docker &> /dev/null; then
    curl -fsSL https://get.docker.com -o get-docker.sh
    sh get-docker.sh
    rm get-docker.sh
    systemctl start docker
    systemctl enable docker
    echo "Docker 安装完成"
else
    echo "Docker 已安装"
fi

# 3. 安装 Docker Compose
echo "3. 安装 Docker Compose..."
if ! command -v docker-compose &> /dev/null; then
    apt install docker-compose -y
    echo "Docker Compose 安装完成"
else
    echo "Docker Compose 已安装"
fi

# 4. 安装 Nginx
echo "4. 安装 Nginx..."
if ! command -v nginx &> /dev/null; then
    apt install nginx -y
    systemctl start nginx
    systemctl enable nginx
    echo "Nginx 安装完成"
else
    echo "Nginx 已安装"
fi

# 5. 安装 Java 17
echo "5. 安装 Java 17..."
if ! command -v java &> /dev/null; then
    apt install openjdk-17-jdk -y
    echo "Java 17 安装完成"
else
    echo "Java 已安装"
fi

# 6. 安装 Node.js
echo "6. 安装 Node.js..."
if ! command -v node &> /dev/null; then
    curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
    apt install nodejs -y
    echo "Node.js 安装完成"
else
    echo "Node.js 已安装"
fi

# 7. 创建项目目录
echo "7. 创建项目目录..."
mkdir -p /opt/zhiyi-qianmian/{backend,frontend,nginx,ssl,backups}
cd /opt/zhiyi-qianmian

# 8. 配置防火墙
echo "8. 配置防火墙..."
ufw allow 80/tcp
ufw allow 443/tcp
ufw allow 22/tcp
ufw --force enable

echo "=========================================="
echo "基础环境安装完成！"
echo "=========================================="
echo ""
echo "下一步："
echo "1. 上传项目代码到 /opt/zhiyi-qianmian/"
echo "2. 配置数据库密码"
echo "3. 构建前端: cd frontend && npm install && npm run build"
echo "4. 配置 Nginx"
echo "5. 启动服务"
echo ""
echo "详细步骤请参考: 项目上线部署指南.md"
