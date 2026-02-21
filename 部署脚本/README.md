# 部署脚本使用说明

## 📋 文件说明

- `quick-deploy.sh` - 快速部署脚本，安装基础环境
- `docker-compose.prod.yml` - Docker Compose 生产环境配置
- `nginx.conf` - Nginx 反向代理配置
- `.env.example` - 环境变量配置示例

## 🚀 快速开始

### 1. 准备服务器

购买云服务器（推荐配置）：
- CPU: 2核以上
- 内存: 4GB以上
- 硬盘: 40GB以上
- 操作系统: Ubuntu 20.04/22.04

### 2. 运行快速部署脚本

```bash
# 上传脚本到服务器
scp quick-deploy.sh root@your-server-ip:/root/

# SSH 连接到服务器
ssh root@your-server-ip

# 运行脚本
bash quick-deploy.sh
```

### 3. 上传项目代码

```bash
# 在服务器上创建项目目录
mkdir -p /opt/zhiyi-qianmian
cd /opt/zhiyi-qianmian

# 上传项目文件（使用 SCP 或 Git）
# 方式1: 使用 SCP
scp -r /path/to/your/project/* root@your-server-ip:/opt/zhiyi-qianmian/

# 方式2: 使用 Git
git clone your-repo-url .
```

### 4. 配置环境变量

```bash
cd /opt/zhiyi-qianmian/部署脚本
cp .env.example .env
nano .env  # 编辑环境变量
```

修改以下内容：
- `MYSQL_ROOT_PASSWORD`: 数据库 root 密码
- `DEEPSEEK_API_KEY`: DeepSeek API Key
- `DATA_ANALYSIS_DEEPSEEK_API_KEY`: 数据分析 DeepSeek API Key

### 5. 构建前端

```bash
cd /opt/zhiyi-qianmian/frontend
npm install
npm run build
```

### 6. 启动服务

```bash
cd /opt/zhiyi-qianmian/部署脚本
docker-compose -f docker-compose.prod.yml up -d
```

### 7. 配置 SSL 证书（HTTPS）

```bash
# 安装 Certbot
apt install certbot python3-certbot-nginx -y

# 获取证书（替换为你的域名）
certbot certonly --standalone -d your-domain.com

# 复制证书到 Nginx 目录
cp /etc/letsencrypt/live/your-domain.com/fullchain.pem /opt/zhiyi-qianmian/部署脚本/ssl/cert.pem
cp /etc/letsencrypt/live/your-domain.com/privkey.pem /opt/zhiyi-qianmian/部署脚本/ssl/key.pem

# 重启 Nginx
docker-compose -f docker-compose.prod.yml restart nginx
```

## 📝 常用命令

### 查看服务状态
```bash
docker-compose -f docker-compose.prod.yml ps
```

### 查看日志
```bash
# 查看所有服务日志
docker-compose -f docker-compose.prod.yml logs

# 查看特定服务日志
docker-compose -f docker-compose.prod.yml logs translation-service
docker-compose -f docker-compose.prod.yml logs nginx
```

### 重启服务
```bash
docker-compose -f docker-compose.prod.yml restart
```

### 停止服务
```bash
docker-compose -f docker-compose.prod.yml down
```

### 更新服务
```bash
# 拉取最新代码
git pull

# 重新构建前端
cd frontend && npm run build

# 重新构建并启动服务
cd 部署脚本
docker-compose -f docker-compose.prod.yml up -d --build
```

## 🔒 安全建议

1. **修改默认密码**：所有服务的密码都要修改
2. **配置防火墙**：只开放必要端口
3. **使用 HTTPS**：配置 SSL 证书
4. **定期备份**：数据库和重要文件
5. **更新系统**：定期更新软件包

## 🆘 故障排查

### 服务无法启动
```bash
# 查看服务状态
docker-compose -f docker-compose.prod.yml ps

# 查看日志
docker-compose -f docker-compose.prod.yml logs
```

### 无法访问网站
```bash
# 检查 Nginx 是否运行
docker ps | grep nginx

# 检查端口是否开放
netstat -tlnp | grep :80
netstat -tlnp | grep :443
```

### 数据库连接失败
```bash
# 检查 MySQL 是否运行
docker ps | grep mysql

# 测试数据库连接
docker exec -it zhiyi-mysql mysql -uroot -p
```

## 📞 需要帮助？

参考主文档：`项目上线部署指南.md`
