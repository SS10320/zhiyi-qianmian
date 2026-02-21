# 🔧 修复 factoryBeanObjectType 错误

## 问题描述

启动 auth-service 时出现错误：
```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

## 根本原因

这是 Spring Boot 3.x 与 Spring Data Redis 版本不兼容导致的。即使排除了 Redis 自动配置，Nacos 或其他依赖可能间接引入了 Redis 相关的类。

## 已应用的修复

### 1. 在 AuthServiceApplication.java 中排除更多配置

```java
@SpringBootApplication(exclude = {
        RedisAutoConfiguration.class,
        RedisReactiveAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        RedisCacheConfiguration.class,  // 新增
        CacheAutoConfiguration.class
})
```

### 2. 在 application.yml 中排除更多配置

```yaml
spring:
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisCacheConfiguration  # 新增
      - org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration
```

## 如果仍然失败

### 方案 1：检查依赖树

```cmd
cd backend
mvn dependency:tree -pl auth-service | findstr redis
```

查看是否有间接依赖引入了 Redis。

### 方案 2：临时移除 Nacos Config 依赖

如果问题仍然存在，可以临时只使用 Nacos Discovery，不使用 Config：

在 `backend/auth-service/pom.xml` 中注释掉：

```xml
<!-- 临时注释，避免版本冲突
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
-->
```

### 方案 3：升级 Spring Cloud Alibaba 版本

当前版本：
- Spring Boot: 3.2.0
- Spring Cloud: 2023.0.0
- Spring Cloud Alibaba: 2022.0.0.0

可以尝试升级到兼容的版本，但需要谨慎测试。

## 重新启动步骤

### 1. 清理并重新编译

```cmd
cd backend
mvn clean install -pl auth-service -DskipTests
```

### 2. 启动服务

```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

### 3. 查看详细错误（如果仍然失败）

```cmd
cd backend
mvn -pl auth-service spring-boot:run -X
```

或

```cmd
cd backend
mvn -pl auth-service spring-boot:run -e
```

## 验证

启动成功后，应该看到：
```
Started AuthServiceApplication in X.XXX seconds
```

然后等待 10-30 秒，在 Nacos 控制台应该能看到 `auth-service` 注册。
