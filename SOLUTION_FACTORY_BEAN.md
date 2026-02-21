# 🔧 factoryBeanObjectType 错误最终解决方案

## 问题

启动 auth-service 时出现：
```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

## 已修复

已添加所有必要的排除项。如果仍然失败，请尝试以下方案：

## 方案 1：临时移除 Nacos Config（推荐）

Nacos Discovery 已足够用于服务注册。可以临时移除 Config 依赖：

在 `backend/auth-service/pom.xml` 中注释掉：

```xml
<!-- 临时注释 Nacos Config，避免版本冲突
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
</dependency>
-->
```

同时，在 `application.yml` 中确保 `import-check` 已禁用：

```yaml
spring:
  cloud:
    nacos:
      config:
        import-check:
          enabled: false
```

## 方案 2：使用系统属性排除

在启动命令中添加：

```cmd
mvn -pl auth-service spring-boot:run -Dspring.autoconfigure.exclude=org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration,org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration
```

## 方案 3：检查并清理依赖

```cmd
cd backend
mvn clean
mvn dependency:purge-local-repository -pl auth-service
mvn install -pl auth-service -DskipTests
```

## 重新启动

```cmd
cd backend
mvn -pl auth-service spring-boot:run
```

## 如果仍然失败

请提供完整的错误日志，特别是：
1. 完整的堆栈跟踪
2. 启动时的所有日志
3. Maven 依赖树（如果有 Redis 相关）

可以使用：
```cmd
cd backend
mvn -pl auth-service spring-boot:run -e -X > auth-service-error.log 2>&1
```

然后查看 `auth-service-error.log` 文件。
