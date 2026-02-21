# 🔍 诊断：auth-service 无法注册到 Nacos

## 当前状态

- ✅ Nacos 正常运行
- ✅ MySQL 正常运行  
- ❌ auth-service 未运行（端口 8081 未监听）
- ❌ 没有服务注册到 Nacos

## 诊断步骤

### 步骤 1：检查编译是否成功

```cmd
cd backend
mvn clean install -pl auth-service -DskipTests
```

**如果编译失败：**
- 查看错误信息
- 检查是否有依赖冲突
- 确认 Java 版本正确（需要 Java 17）

### 步骤 2：尝试启动服务

```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

**观察启动日志，查找：**

#### ✅ 成功标志：
```
Started AuthServiceApplication in X.XXX seconds
```

#### ❌ 错误标志：

**1. factoryBeanObjectType 错误（应该已解决）**
```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType'
```
**解决：** 已移除 Nacos Config，应该不会再出现

**2. Nacos 连接失败**
```
Fail to connect server, after trying X times
```
**解决：** 
- 确认 Nacos 已完全启动（等待 30-60 秒）
- 检查 `application.yml` 中的 `server-addr: localhost:8848`

**3. 端口被占用**
```
Port 8081 is already in use
```
**解决：** 
```cmd
netstat -ano | findstr ":8081"
taskkill /PID <进程ID> /F
```

**4. 数据库连接失败**
```
Communications link failure
```
**解决：** 
- 确认 MySQL 在运行
- 检查 `application.yml` 中的数据库配置（端口 3307）

### 步骤 3：检查配置

确认 `backend/auth-service/src/main/resources/application.yml`：

```yaml
server:
  port: 8081

spring:
  application:
    name: auth-service
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: public
```

### 步骤 4：验证服务注册

启动成功后，等待 10-30 秒，然后：

1. **检查端口：**
   ```cmd
   netstat -an | findstr ":8081"
   ```
   应该看到 `LISTENING`

2. **检查 Nacos：**
   - 访问：`http://localhost:8848/nacos`
   - 查看"服务列表"
   - 应该看到 `auth-service`

3. **使用 API：**
   ```cmd
   curl http://localhost:8848/nacos/v1/ns/service/list
   ```

## 快速修复脚本

使用以下脚本启动并查看详细日志：

```cmd
start-auth-with-logs.cmd
```

这个脚本会：
1. 编译服务并保存日志
2. 启动服务并显示实时日志
3. 如果失败，显示错误信息

## 常见问题

### Q: 服务启动但立即退出？

**A:** 可能是：
- 启动时抛出异常
- 配置错误导致无法连接数据库/Nacos
- 端口冲突

**解决：** 查看完整启动日志

### Q: 服务启动但 Nacos 中看不到？

**A:** 可能是：
- Nacos 连接失败（检查日志中的连接错误）
- 服务名配置错误
- 注册延迟（等待 30 秒）

**解决：** 
1. 检查启动日志中的 Nacos 相关错误
2. 确认 `spring.application.name: auth-service`
3. 等待更长时间

### Q: 仍然出现 factoryBeanObjectType 错误？

**A:** 说明 Nacos Config 依赖可能还在类路径中

**解决：**
1. 确认 `pom.xml` 中 Nacos Config 已注释
2. 清理并重新编译：
   ```cmd
   cd backend
   mvn clean
   mvn install -pl auth-service -DskipTests
   ```

## 下一步

请运行 `start-auth-with-logs.cmd`，然后把启动日志（特别是错误信息）发给我，我会帮你分析具体问题。
