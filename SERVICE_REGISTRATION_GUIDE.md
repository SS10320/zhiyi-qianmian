# 📋 服务注册机制说明

## 🔍 为什么服务会消失？

Nacos 的服务注册是**动态的**：
- ✅ 服务启动时，自动注册到 Nacos
- ❌ 服务停止时，Nacos 会自动清理注册信息
- ⏱️ 如果服务心跳超时（默认约 15-30 秒），也会被清理

## 📊 当前状态

从检查结果看：
- ✅ Nacos 正在运行（端口 8848）
- ❌ Gateway 未运行（端口 8080 未监听）
- ❌ auth-service 可能也未运行

## 🚀 重新启动服务

### 步骤 1：检查基础设施

```cmd
cd docker
docker compose ps
```

确保 MySQL、Redis、Nacos 都在运行。

### 步骤 2：启动 Gateway

**在第一个终端窗口：**

```cmd
cd backend
mvn -pl gateway spring-boot:run
```

等待看到：
```
Started GatewayServiceApplication in X.XXX seconds
```

### 步骤 3：启动 auth-service

**在第二个终端窗口：**

```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

等待看到：
```
Started AuthServiceApplication in X.XXX seconds
```

### 步骤 4：等待服务注册

服务启动后，需要等待 **10-30 秒** 才能注册到 Nacos。

### 步骤 5：验证注册

1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 登录：用户名 `nacos`，密码 `nacos`
3. 进入 **服务管理** → **服务列表**
4. 刷新页面，应该看到：
   - `gateway-service` ✅
   - `auth-service` ✅

## ⚠️ 注意事项

### 1. 服务必须持续运行

- 如果关闭了服务终端窗口，服务会停止
- 服务停止后，Nacos 会自动清理注册信息
- 需要保持服务在运行状态

### 2. 服务注册需要时间

- 服务启动后，不是立即注册的
- 通常需要 10-30 秒
- 如果立即查看 Nacos，可能看不到服务

### 3. 心跳机制

- 服务会定期向 Nacos 发送心跳
- 如果心跳超时，服务会被标记为不健康
- 长时间无心跳，服务会被清理

## 🔧 快速检查命令

### 检查服务状态

```cmd
check-services.cmd
```

### 检查端口占用

```cmd
netstat -an | findstr ":8080 :8081 :8848"
```

### 查看 Nacos 日志

```cmd
cd docker
docker compose logs nacos --tail=50
```

## 📝 服务注册配置

### Gateway 配置

`backend/gateway/src/main/resources/application.yml`:

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: public
```

### auth-service 配置

`backend/auth-service/src/main/resources/application.yml`:

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: public
```

## 🎯 完整启动流程

```cmd
# 1. 检查基础设施
cd docker
docker compose ps

# 2. 启动 Gateway（终端 1）
cd ..\backend
mvn -pl gateway spring-boot:run

# 3. 启动 auth-service（终端 2）
cd backend
mvn -pl auth-service spring-boot:run

# 4. 等待 30 秒

# 5. 验证 Nacos 注册
# 访问 http://localhost:8848/nacos

# 6. 测试 Gateway 转发
curl http://localhost:8080/api/auth/health
```

## 💡 提示

- 保持服务终端窗口打开，不要关闭
- 如果需要停止服务，按 `Ctrl+C`
- 服务停止后，需要重新启动才能注册
- 如果 Nacos 重启，所有服务需要重新注册
