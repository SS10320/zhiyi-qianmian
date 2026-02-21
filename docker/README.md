# Docker 容器化配置

## 服务说明

本目录包含"智译千面"项目的基础设施容器化配置。

### 包含服务

1. **Nacos** - 服务注册与配置中心（端口：8848）
2. **MySQL** - 数据库（端口：3306）
3. **Redis** - 缓存（端口：6379）
4. **AI服务** - LLaMA 3转译服务（端口：5000）

## 快速启动

### 1. 启动所有服务
```bash
docker-compose up -d
```

### 2. 查看服务状态
```bash
docker-compose ps
```

### 3. 查看日志
```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f nacos
docker-compose logs -f mysql
```

### 4. 停止服务
```bash
docker-compose down
```

### 5. 停止并删除数据卷
```bash
docker-compose down -v
```

## 服务访问

- **Nacos控制台**: http://localhost:8848/nacos
  - 默认用户名/密码: nacos/nacos

- **MySQL**: localhost:3306
  - 用户名/密码: root/root
  - 数据库: zhiyi_qianmian

- **Redis**: localhost:6379
  - 无密码

- **AI服务**: http://localhost:5000

## 数据持久化

所有数据存储在Docker volumes中：
- `mysql-data`: MySQL数据
- `redis-data`: Redis数据
- `nacos-data`: Nacos数据
- `nacos-logs`: Nacos日志
- `ai-models`: AI模型文件

## 注意事项

1. **首次启动**: MySQL会自动执行`init-sql`目录下的SQL脚本初始化数据库
2. **Nacos配置**: 首次启动需要等待MySQL就绪，Nacos会自动连接
3. **AI模型**: AI服务需要单独下载LLaMA 3模型文件，或挂载已有模型目录
4. **端口冲突**: 确保本地端口8848、3306、6379、5000未被占用

## 环境变量配置

可以通过修改`docker-compose.yml`中的`environment`部分来调整服务配置。

## 生产环境建议

1. 修改默认密码
2. 配置数据备份策略
3. 使用外部存储挂载模型文件
4. 配置日志轮转
5. 设置资源限制（CPU、内存）
