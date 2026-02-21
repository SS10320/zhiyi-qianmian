# 🔧 修复 auth-service Nacos 注册问题

## 问题描述

从 Nacos 控制台可以看到：
- ✅ Gateway 服务已注册
- ❌ auth-service 未注册

这导致 Gateway 无法找到 auth-service，返回 500 错误。

## 根本原因

`auth-service` 的 `pom.xml` 中 Nacos 依赖被注释掉了，导致无法注册到 Nacos。

## 修复内容

### 1. 添加 Nacos 依赖

在 `backend/auth-service/pom.xml` 中添加：

```xml
<!-- Nacos 服务发现和配置中心 -->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
```

### 2. 启用服务发现

在 `AuthServiceApplication.java` 中添加 `@EnableDiscoveryClient` 注解：

```java
@EnableDiscoveryClient  // 启用服务发现，注册到 Nacos
@SpringBootApplication(...)
public class AuthServiceApplication {
    ...
}
```

## 启动步骤

### 步骤 1：重新编译 auth-service

```cmd
cd backend
mvn clean install -pl auth-service -DskipTests
```

### 步骤 2：启动 auth-service

```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

### 步骤 3：等待服务注册

启动后等待约 10-30 秒，让服务注册到 Nacos。

### 步骤 4：验证 Nacos 注册

1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 进入 **服务管理** → **服务列表**
3. 应该看到两个服务：
   - `gateway-service` ✅
   - `auth-service` ✅

### 步骤 5：测试 Gateway 转发

```cmd
curl http://localhost:8080/api/auth/health
```

或访问浏览器：`http://localhost:8080/api/auth/health`

**预期结果：**
- 如果 auth-service 已启动并注册：返回 200 OK 和 JSON 响应
- 如果 auth-service 未启动：返回 503 Service Unavailable

## 验证清单

- [ ] auth-service 的 pom.xml 已添加 Nacos 依赖
- [ ] AuthServiceApplication 已添加 @EnableDiscoveryClient
- [ ] auth-service 已重新编译
- [ ] auth-service 已启动
- [ ] Nacos 控制台显示 auth-service 已注册
- [ ] Gateway 可以成功转发请求到 auth-service

## 如果仍然有问题

### 问题 1：编译错误

**检查：**
- Maven 依赖是否正确下载
- 版本是否兼容

**解决：**
```cmd
cd backend
mvn clean install -pl auth-service -DskipTests
```

### 问题 2：启动失败

**检查：**
- 查看启动日志中的错误信息
- 检查数据库连接配置
- 检查 Nacos 连接配置

**解决：**
- 确保 MySQL 和 Nacos 都在运行
- 检查 `application.yml` 中的配置

### 问题 3：未注册到 Nacos

**检查：**
- Nacos 服务是否运行
- `application.yml` 中的 Nacos 配置是否正确
- 启动日志中是否有 Nacos 连接错误

**解决：**
- 检查 Nacos 控制台：`http://localhost:8848/nacos`
- 查看 auth-service 启动日志
- 确认 `spring.cloud.nacos.discovery.server-addr` 配置正确

## 相关文件

- `backend/auth-service/pom.xml` - 添加 Nacos 依赖
- `backend/auth-service/src/main/java/com/zhiyiqianmian/auth/AuthServiceApplication.java` - 添加 @EnableDiscoveryClient
- `backend/auth-service/src/main/resources/application.yml` - Nacos 配置（已存在）
