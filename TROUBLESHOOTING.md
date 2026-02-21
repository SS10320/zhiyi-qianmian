# 🔧 Gateway 500 错误排查指南

## 问题现象

访问 `http://localhost:8080/api/auth/health` 时返回 **500 Internal Server Error**。

## 可能原因

### 1. auth-service 未启动（最常见）

**检查方法：**
```cmd
netstat -an | findstr :8081
```

如果没有看到 `LISTENING`，说明 auth-service 未启动。

**解决方案：**
```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

等待看到 `Started AuthServiceApplication` 表示启动成功。

---

### 2. auth-service 未注册到 Nacos

**检查方法：**
1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 登录：用户名 `nacos`，密码 `nacos`
3. 进入 **服务管理** → **服务列表**
4. 查看是否有 `auth-service` 注册

**解决方案：**
- 确保 auth-service 的 `application.yml` 中配置了 Nacos 服务发现
- 确保 Nacos 服务正在运行
- 重启 auth-service

---

### 3. Gateway 路由配置问题

**检查方法：**
查看 `backend/gateway/src/main/resources/application.yml`：

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: lb://auth-service  # 使用负载均衡
          predicates:
            - Path=/api/auth/**
```

**解决方案：**
- 确保路由配置正确
- 确保使用了 `lb://` 前缀（表示从服务发现中查找服务）
- 重启 Gateway

---

### 4. Nacos 服务发现未配置

**检查方法：**
查看 Gateway 的 `application.yml`，确保配置了 Nacos 服务发现：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: public
```

**解决方案：**
- 确保 Nacos 服务正在运行
- 确保 Gateway 已注册到 Nacos
- 检查 Nacos 控制台，确认 `gateway-service` 已注册

---

## 🔍 完整排查步骤

### 步骤 1：检查服务运行状态

```cmd
# 检查 Gateway (端口 8080)
netstat -an | findstr :8080

# 检查 auth-service (端口 8081)
netstat -an | findstr :8081
```

**预期结果：**
- Gateway 应该显示 `LISTENING`
- auth-service 应该显示 `LISTENING`（如果已启动）

---

### 步骤 2：检查 Nacos 服务注册

1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 登录：`nacos` / `nacos`
3. 进入 **服务管理** → **服务列表**

**预期结果：**
- 应该看到 `gateway-service` 已注册
- 应该看到 `auth-service` 已注册（如果已启动）

---

### 步骤 3：启动 auth-service

如果 auth-service 未启动：

```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

等待看到：
```
Started AuthServiceApplication in X.XXX seconds
```

---

### 步骤 4：验证服务注册

启动 auth-service 后，等待约 10-30 秒，然后：

1. 刷新 Nacos 控制台
2. 确认 `auth-service` 出现在服务列表中
3. 点击 `auth-service`，查看实例列表，确认有一个实例在运行

---

### 步骤 5：重新测试

```cmd
curl http://localhost:8080/api/auth/health
```

或访问浏览器：`http://localhost:8080/api/auth/health`

**预期结果：**
- 如果 auth-service 已启动并注册：返回 200 OK 和 JSON 响应
- 如果 auth-service 未启动：返回 503 Service Unavailable（说明路由配置正确）
- 如果仍然 500：查看 Gateway 和 auth-service 的日志

---

## 📋 快速修复清单

- [ ] Docker Desktop 已启动
- [ ] 基础设施服务已启动（MySQL、Redis、Nacos）
- [ ] Gateway 服务已启动（端口 8080）
- [ ] Gateway 已注册到 Nacos
- [ ] auth-service 服务已启动（端口 8081）
- [ ] auth-service 已注册到 Nacos
- [ ] Nacos 控制台显示两个服务都已注册

---

## 🚀 完整启动顺序

```cmd
# 1. 启动基础设施
cd docker
docker compose up -d

# 2. 启动 Gateway（在一个终端）
cd ..\backend
mvn -pl gateway spring-boot:run

# 3. 启动 auth-service（在另一个终端）
cd backend
mvn -pl auth-service spring-boot:run

# 4. 等待两个服务都启动完成

# 5. 验证 Nacos 注册
# 访问 http://localhost:8848/nacos

# 6. 测试 Gateway 转发
curl http://localhost:8080/api/auth/health
```

---

## 📝 日志查看

### Gateway 日志
Gateway 启动时的控制台输出，查找：
- 路由配置信息
- Nacos 注册信息
- 错误信息

### auth-service 日志
auth-service 启动时的控制台输出，查找：
- 数据库连接信息
- Nacos 注册信息
- 错误信息

### Nacos 日志
```cmd
cd docker
docker compose logs nacos
```

---

## ⚠️ 常见错误

### 错误 1：503 Service Unavailable
**原因**：auth-service 未启动或未注册到 Nacos
**解决**：启动 auth-service 并等待注册

### 错误 2：500 Internal Server Error
**原因**：Gateway 无法连接到 auth-service，或 auth-service 内部错误
**解决**：
1. 检查 auth-service 是否运行
2. 检查 Nacos 服务注册
3. 查看 auth-service 日志

### 错误 3：404 Not Found
**原因**：路由配置不匹配
**解决**：检查 Gateway 路由配置

---

## 🔗 相关文档

- [快速启动指南](./README_QUICK_START.md)
- [Gateway 启动指南](./backend/START_GATEWAY.md)
