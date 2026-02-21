# 🔧 brand-service 启动问题排查

## 当前问题

1. **brand-service 启动失败** - BUILD FAILURE
2. **Gateway 未运行** - 端口 8080 未监听

## 问题分析

### 问题 1：命令执行目录错误

**错误信息：**
```
Could not find the selected project in the reactor: brand-service
```

**原因：** 在错误的目录下运行了 Maven 命令

**解决：** 必须在 `backend` 目录下运行，或使用项目根目录的脚本

### 问题 2：Gateway 未运行

**错误信息：**
```
curl: (7) Failed to connect to localhost port 8080
```

**原因：** Gateway 服务未启动

**解决：** 需要先启动 Gateway

## 解决步骤

### 步骤 1：启动 Gateway（如果未运行）

```cmd
start-gateway.cmd
```

或手动：

```cmd
cd backend
mvn -pl gateway spring-boot:run
```

### 步骤 2：启动 brand-service

**方法 1：使用脚本（推荐）**

```cmd
start-brand-service.cmd
```

**方法 2：手动启动**

```cmd
cd backend
mvn clean install -pl brand-service -DskipTests
mvn -pl brand-service spring-boot:run
```

## 启动顺序

### 推荐启动顺序

1. **Docker 服务**（如果未运行）
   ```cmd
   cd docker
   docker compose up -d
   ```

2. **Gateway**（必须先启动）
   ```cmd
   start-gateway.cmd
   ```

3. **auth-service**
   ```cmd
   START_AUTH_SERVICE_FINAL.cmd
   ```

4. **brand-service**
   ```cmd
   start-brand-service.cmd
   ```

## 验证步骤

### 1. 检查服务状态

```cmd
check-all-services.cmd
```

### 2. 检查端口

```cmd
netstat -an | findstr ":8080"  # Gateway
netstat -an | findstr ":8081"  # auth-service
netstat -an | findstr ":8083"  # brand-service
```

### 3. 检查 Nacos

访问 `http://localhost:8848/nacos`，查看"服务列表"：
- gateway-service
- auth-service
- brand-service

### 4. 测试 Gateway 路由

```bash
# 测试 auth-service
curl http://localhost:8080/api/auth/health

# 测试 brand-service
curl http://localhost:8080/api/brand/health
```

## 常见错误

### 错误 1：Could not find the selected project

**解决：** 确保在 `backend` 目录下运行，或使用项目根目录的脚本

### 错误 2：factoryBeanObjectType

**解决：** 已修复，如果仍然出现，检查是否所有 Redis 排除都已配置

### 错误 3：数据库连接失败

**检查：**
- MySQL 是否运行（端口 3307）
- 密码是否正确（rt10320A@）

### 错误 4：Nacos 连接失败

**检查：**
- Nacos 是否运行
- 地址是否正确（localhost:8848）

## 下一步

1. ✅ 先启动 Gateway
2. ✅ 再启动 brand-service
3. ✅ 验证服务注册
4. ✅ 测试路由转发
