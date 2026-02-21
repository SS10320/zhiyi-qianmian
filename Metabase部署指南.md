# Metabase 部署指南

## 一、Metabase 简介

Metabase 是一个开源的数据可视化工具，可以连接各种数据库（MySQL、PostgreSQL、SQLite 等），通过简单的点选操作创建图表和仪表盘。

**主要特点：**
- 🎨 无需编程，通过可视化界面创建图表
- 📊 支持多种图表类型（折线图、柱状图、饼图、地图等）
- 🔗 支持连接多种数据源
- 👥 支持多用户协作和权限管理
- 🚀 部署简单，支持 Docker

## 二、部署方式

### 方式A：Docker 部署（推荐，最简单）

#### 1. 确保已安装 Docker

检查 Docker 是否已安装：
```bash
docker --version
```

如果没有安装，请访问：https://www.docker.com/get-started

#### 2. 启动 Metabase

**Windows PowerShell：**
```powershell
docker run -d `
  -p 3000:3000 `
  -e "MB_DB_TYPE=mysql" `
  -e "MB_DB_DBNAME=zhiyi_qianmian" `
  -e "MB_DB_PORT=3307" `
  -e "MB_DB_USER=root" `
  -e "MB_DB_PASS=rt10320A@" `
  -e "MB_DB_HOST=host.docker.internal" `
  --name metabase `
  --restart unless-stopped `
  metabase/metabase:latest
```

**Linux/Mac：**
```bash
docker run -d \
  -p 3000:3000 \
  -e "MB_DB_TYPE=mysql" \
  -e "MB_DB_DBNAME=zhiyi_qianmian" \
  -e "MB_DB_PORT=3307" \
  -e "MB_DB_USER=root" \
  -e "MB_DB_PASS=rt10320A@" \
  -e "MB_DB_HOST=host.docker.internal" \
  --name metabase \
  --restart unless-stopped \
  metabase/metabase:latest
```

**注意：** 
- Windows 使用 `host.docker.internal` 访问宿主机 MySQL
- Linux/Mac 如果 MySQL 在宿主机，可能需要使用 `172.17.0.1` 或宿主机 IP

#### 3. 验证部署

等待 30-60 秒后，打开浏览器访问：
```
http://localhost:3000
```

如果看到 Metabase 设置页面，说明部署成功！

### 方式B：使用 Docker Compose（推荐用于生产环境）

#### 1. 创建 docker-compose.yml

在项目根目录创建 `docker-compose.metabase.yml`：

```yaml
version: '3.8'

services:
  metabase:
    image: metabase/metabase:latest
    container_name: metabase
    ports:
      - "3000:3000"
    environment:
      MB_DB_TYPE: mysql
      MB_DB_DBNAME: zhiyi_qianmian
      MB_DB_PORT: 3307
      MB_DB_USER: root
      MB_DB_PASS: rt10320A@
      MB_DB_HOST: host.docker.internal
      # 可选：使用外部数据库存储 Metabase 自身的数据（推荐生产环境）
      # MB_DB_TYPE: postgres
      # MB_DB_DBNAME: metabase
      # MB_DB_PORT: 5432
      # MB_DB_USER: metabase
      # MB_DB_PASS: metabase_password
      # MB_DB_HOST: postgres
    volumes:
      - metabase-data:/metabase-data
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:3000/api/health"]
      interval: 15s
      timeout: 5s
      retries: 5

volumes:
  metabase-data:
```

#### 2. 启动服务

```bash
docker-compose -f docker-compose.metabase.yml up -d
```

#### 3. 查看日志

```bash
docker-compose -f docker-compose.metabase.yml logs -f metabase
```

### 方式C：直接安装（不推荐，复杂）

如果不想使用 Docker，可以参考官方文档：
https://www.metabase.com/docs/latest/installation-and-operation/installation.html

## 三、首次设置

### 1. 访问 Metabase

打开浏览器访问：`http://localhost:3000`

### 2. 创建管理员账号

首次访问会看到设置页面，填写：
- **姓名**：你的名字
- **邮箱**：管理员邮箱（用于登录）
- **密码**：设置一个强密码
- **公司名称**：可选

点击"下一步"。

### 3. 添加数据源（可选）

如果 Docker 启动时已经配置了 MySQL 连接，Metabase 会自动连接。如果没有，可以手动添加：

1. 点击左侧菜单的"数据库"
2. 点击"添加数据库"
3. 选择"MySQL"
4. 填写连接信息：
   - **名称**：智译千面数据库
   - **主机**：host.docker.internal（Windows）或宿主机 IP
   - **端口**：3307
   - **数据库名**：zhiyi_qianmian
   - **用户名**：root
   - **密码**：rt10320A@
5. 点击"保存"

### 4. 测试连接

点击"测试连接"，如果显示"连接成功"，说明配置正确。

## 四、基本使用

### 1. 查看数据表

1. 点击左侧菜单的"浏览数据"
2. 选择"数据库" → "智译千面数据库"
3. 可以看到所有数据表：
   - `product_sales` - 商品销售数据
   - `product_info` - 商品信息
   - `data_analysis_result` - AI 分析结果
   - `brand_registration` - 品牌登记
   - 等等

### 2. 创建简单查询

1. 点击"新建" → "问题"
2. 选择数据表（如 `product_sales`）
3. 选择可视化方式：
   - **表格**：查看原始数据
   - **折线图**：显示趋势
   - **柱状图**：对比数据
   - **饼图**：占比分析
   - 等等
4. 配置字段和筛选条件
5. 点击"可视化"查看结果

### 3. 创建仪表盘

1. 点击"新建" → "仪表盘"
2. 输入仪表盘名称（如"商品销售分析"）
3. 点击"添加卡片"
4. 选择之前创建的问题，或创建新问题
5. 调整卡片大小和位置
6. 保存仪表盘

### 4. 示例：创建销售趋势图

**步骤：**
1. 新建问题 → 选择 `product_sales` 表
2. 选择字段：
   - X 轴：`date`（日期）
   - Y 轴：`sales`（销售额）- 聚合方式选择"求和"
3. 选择可视化类型：折线图
4. 添加筛选条件（可选）：
   - `date` 在最近 30 天
   - `marketplace` = "US"
5. 点击"可视化"
6. 保存问题

### 5. 示例：创建数据摘要卡片

**步骤：**
1. 新建问题 → 选择 `product_sales` 表
2. 选择字段：
   - `sales`（销售额）- 聚合方式选择"求和"
3. 选择可视化类型：数字
4. 添加筛选条件（可选）
5. 保存问题
6. 添加到仪表盘

## 五、与项目集成

### 1. 在 application.yml 中配置（可选）

如果需要在后端代码中调用 Metabase API，可以配置：

```yaml
data-analysis:
  metabase:
    enabled: ${METABASE_ENABLED:true}  # 启用 Metabase 集成
    url: ${METABASE_URL:http://localhost:3000}  # Metabase 服务地址
    username: ${METABASE_USERNAME:admin@example.com}  # Metabase 管理员邮箱
    password: ${METABASE_PASSWORD:your-password}  # Metabase 管理员密码
```

### 2. 在前端页面中嵌入 Metabase（可选）

Metabase 支持 iframe 嵌入，可以在前端页面中嵌入 Metabase 仪表盘：

```vue
<template>
  <div class="metabase-embed">
    <iframe
      :src="metabaseUrl"
      frameborder="0"
      width="100%"
      height="800"
      allowtransparency
    />
  </div>
</template>

<script setup>
const metabaseUrl = 'http://localhost:3000/public/dashboard/your-dashboard-id'
</script>
```

**注意：** 需要将仪表盘设置为"公开"才能嵌入。

## 六、常用操作

### 查看 Metabase 日志

```bash
docker logs -f metabase
```

### 重启 Metabase

```bash
docker restart metabase
```

### 停止 Metabase

```bash
docker stop metabase
```

### 删除 Metabase（保留数据）

```bash
docker stop metabase
docker rm metabase
```

### 完全删除 Metabase（包括数据）

```bash
docker stop metabase
docker rm metabase
docker volume rm metabase-data  # 如果使用了 volume
```

## 七、生产环境建议

### 1. 使用外部数据库存储 Metabase 元数据

默认情况下，Metabase 使用 H2 数据库存储自身数据。生产环境建议使用 PostgreSQL 或 MySQL：

```yaml
environment:
  MB_DB_TYPE: postgres
  MB_DB_DBNAME: metabase
  MB_DB_PORT: 5432
  MB_DB_USER: metabase_user
  MB_DB_PASS: secure_password
  MB_DB_HOST: postgres-host
```

### 2. 配置 HTTPS

使用 Nginx 反向代理配置 HTTPS：

```nginx
server {
    listen 443 ssl;
    server_name metabase.yourdomain.com;
    
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
    location / {
        proxy_pass http://localhost:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 3. 定期备份

备份 Metabase 数据库和配置文件。

### 4. 监控和告警

配置监控和告警，确保 Metabase 服务正常运行。

## 八、常见问题

### Q: 无法连接到 MySQL 数据库？

**A:** 检查以下几点：
1. MySQL 服务是否运行
2. 端口是否正确（3307）
3. 防火墙是否允许连接
4. Windows 使用 `host.docker.internal`，Linux/Mac 可能需要使用宿主机 IP
5. MySQL 用户是否有远程连接权限

**解决方案（Linux/Mac）：**
```bash
# 查看宿主机 IP
ip addr show docker0
# 或使用
hostname -I | awk '{print $1}'
```

### Q: Metabase 启动很慢？

**A:** 首次启动需要下载镜像和初始化数据库，可能需要几分钟。后续启动会快很多。

### Q: 如何重置管理员密码？

**A:** 
1. 停止 Metabase：`docker stop metabase`
2. 删除 Metabase 容器：`docker rm metabase`
3. 删除数据卷（如果使用）：`docker volume rm metabase-data`
4. 重新启动，会重新显示设置页面

### Q: 如何更新 Metabase？

**A:**
```bash
docker stop metabase
docker rm metabase
docker pull metabase/metabase:latest
# 然后重新运行 docker run 命令（使用相同的参数）
```

### Q: 如何查看 Metabase 的版本？

**A:** 访问 `http://localhost:3000/api/health`，会返回版本信息。

## 九、参考资源

- **Metabase 官方文档**：https://www.metabase.com/docs/
- **Metabase 社区**：https://discourse.metabase.com/
- **Docker Hub**：https://hub.docker.com/r/metabase/metabase
- **GitHub**：https://github.com/metabase/metabase

## 十、快速启动脚本

创建 `start-metabase.ps1`（Windows）或 `start-metabase.sh`（Linux/Mac）：

**Windows (start-metabase.ps1):**
```powershell
Write-Host "启动 Metabase..." -ForegroundColor Green

docker run -d `
  -p 3000:3000 `
  -e "MB_DB_TYPE=mysql" `
  -e "MB_DB_DBNAME=zhiyi_qianmian" `
  -e "MB_DB_PORT=3307" `
  -e "MB_DB_USER=root" `
  -e "MB_DB_PASS=rt10320A@" `
  -e "MB_DB_HOST=host.docker.internal" `
  --name metabase `
  --restart unless-stopped `
  metabase/metabase:latest

Write-Host "Metabase 已启动！" -ForegroundColor Green
Write-Host "访问地址: http://localhost:3000" -ForegroundColor Cyan
Write-Host "查看日志: docker logs -f metabase" -ForegroundColor Yellow
```

**Linux/Mac (start-metabase.sh):**
```bash
#!/bin/bash

echo "启动 Metabase..."

docker run -d \
  -p 3000:3000 \
  -e "MB_DB_TYPE=mysql" \
  -e "MB_DB_DBNAME=zhiyi_qianmian" \
  -e "MB_DB_PORT=3307" \
  -e "MB_DB_USER=root" \
  -e "MB_DB_PASS=rt10320A@" \
  -e "MB_DB_HOST=host.docker.internal" \
  --name metabase \
  --restart unless-stopped \
  metabase/metabase:latest

echo "Metabase 已启动！"
echo "访问地址: http://localhost:3000"
echo "查看日志: docker logs -f metabase"
```

**使用方法：**
- Windows: `powershell -ExecutionPolicy Bypass -File start-metabase.ps1`
- Linux/Mac: `chmod +x start-metabase.sh && ./start-metabase.sh`

---

**提示：** 部署完成后，建议先创建几个示例查询和仪表盘，熟悉 Metabase 的使用方式，然后再根据实际需求创建更复杂的可视化。
