# 🚨 快速修复：Nacos 中没有服务

## 当前问题

- ✅ Nacos 正常运行
- ❌ auth-service 未启动（端口 8081 未监听）
- ❌ 没有服务注册到 Nacos

## 解决方案

### 步骤 1：重新启动 auth-service

**方法 A：使用调试脚本（推荐，可以看到详细错误）**

```cmd
start-auth-service-debug.cmd
```

**方法 B：手动启动**

```cmd
cd backend
mvn clean install -pl auth-service -DskipTests
mvn -pl auth-service spring-boot:run
```

### 步骤 2：查看启动日志

启动时注意查看以下信息：

**成功标志：**
```
Started AuthServiceApplication in X.XXX seconds
```

**Nacos 注册标志：**
```
Registering service with nacos, service name: auth-service
```

**错误标志：**
- `factoryBeanObjectType` - Redis 版本冲突（应该已解决）
- `Fail to connect server` - Nacos 连接失败
- `Connection refused` - Nacos 未启动或端口错误

### 步骤 3：验证服务注册

启动成功后，等待 10-30 秒，然后：

1. **检查端口：**
   ```cmd
   netstat -an | findstr ":8081"
   ```
   应该看到 `LISTENING` 状态

2. **检查 Nacos 控制台：**
   - 访问：`http://localhost:8848/nacos`
   - 用户名：`nacos`，密码：`nacos`
   - 进入"服务管理" -> "服务列表"
   - 应该看到 `auth-service`

3. **使用 API 检查：**
   ```cmd
   curl http://localhost:8848/nacos/v1/ns/service/list?pageNo=1^&pageSize=10
   ```
   应该返回包含 `auth-service` 的 JSON

## 如果仍然失败

### 检查 1：确认 Docker 服务运行

```cmd
docker ps
```

应该看到 `nacos-server` 和 `mysql-server` 都在运行。

### 检查 2：查看完整错误日志

如果启动失败，请：
1. 复制完整的错误信息
2. 特别关注 `factoryBeanObjectType` 相关的错误
3. 检查是否有其他依赖冲突

### 检查 3：确认配置正确

检查 `backend/auth-service/src/main/resources/application.yml`：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848  # 确保这个地址正确
        namespace: public
```

## 预期结果

启动成功后：
- ✅ 端口 8081 在监听
- ✅ Nacos 控制台显示 `auth-service`
- ✅ 服务健康状态为"健康"
