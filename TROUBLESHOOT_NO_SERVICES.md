# 🔍 排查：Nacos 中没有服务注册

## 当前状态

- ✅ Nacos 已启动并可访问
- ❌ 服务列表为空（没有服务注册）

## 可能的原因

### 1. auth-service 未成功启动

**检查方法：**
```cmd
netstat -an | findstr ":8081"
```

如果没有输出，说明 auth-service 没有在监听端口 8081。

**解决方法：**
1. 检查启动日志，看是否有错误
2. 重新启动服务：
   ```cmd
   restart-auth-service.cmd
   ```

### 2. auth-service 启动失败（factoryBeanObjectType 错误）

如果仍然出现 `factoryBeanObjectType` 错误，说明方案二（移除 Nacos Config）可能还不够。

**进一步排查：**
1. 查看完整的启动日志
2. 检查是否有其他 Redis 相关的依赖冲突

### 3. Nacos 连接失败

**检查方法：**
```cmd
curl http://localhost:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=10
```

**解决方法：**
1. 确认 Nacos 完全启动（等待 30-60 秒）
2. 检查防火墙设置
3. 确认 `application.yml` 中的 Nacos 地址正确：
   ```yaml
   spring:
     cloud:
       nacos:
         discovery:
           server-addr: localhost:8848
   ```

### 4. 服务启动但注册失败

**检查方法：**
查看 auth-service 的启动日志，寻找以下信息：
- `Nacos discovery server address: localhost:8848`
- `Registering service with Nacos...`
- 任何 Nacos 相关的错误信息

**常见错误：**
- `Fail to connect server` - Nacos 连接失败
- `No DataSource set` - Nacos 数据库未初始化（已解决）
- `Connection refused` - Nacos 未完全启动

## 排查步骤

### 步骤 1：检查服务是否在运行

```cmd
netstat -an | findstr ":8081"
```

### 步骤 2：检查 Java 进程

```cmd
jps -l
```

或

```cmd
Get-Process -Name java | Select-Object Id, ProcessName
```

### 步骤 3：查看启动日志

如果服务正在运行，查看控制台输出，寻找：
- `Started AuthServiceApplication`
- Nacos 注册相关的日志
- 任何错误信息

### 步骤 4：测试 Nacos API

```cmd
curl http://localhost:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=10
```

### 步骤 5：检查 Nacos 控制台

访问：`http://localhost:8848/nacos`
- 用户名：`nacos`
- 密码：`nacos`
- 查看"服务列表"

## 快速修复

### 如果 auth-service 未启动：

1. **重新启动服务：**
   ```cmd
   cd backend
   mvn clean install -pl auth-service -DskipTests
   mvn -pl auth-service spring-boot:run
   ```

2. **查看详细错误：**
   ```cmd
   cd backend
   mvn -pl auth-service spring-boot:run -e -X
   ```

### 如果 auth-service 已启动但未注册：

1. **等待 10-30 秒**（服务注册需要时间）

2. **检查日志中是否有 Nacos 连接错误**

3. **重启服务**（有时需要重启才能重新注册）

## 验证成功

服务成功注册后，在 Nacos 控制台应该看到：
- 服务名：`auth-service`
- 实例数：1
- 健康实例数：1
