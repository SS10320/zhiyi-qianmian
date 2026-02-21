# 🔧 最终修复 factoryBeanObjectType 错误

## 问题

即使移除了 Nacos Config，仍然出现：
```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

## 根本原因

这个错误通常是因为：
1. **Spring Boot 3.x 与 Spring Data Redis 版本不兼容**
2. **Nacos Discovery 或其他依赖间接引入了 Redis 相关类**
3. **类路径中仍有 Redis 相关的自动配置类**

## 解决方案

### 方案 1：完全排除 Redis 相关依赖（推荐）

#### 步骤 1：检查是否有间接依赖

```cmd
cd backend
mvn dependency:tree -pl auth-service | findstr redis
```

#### 步骤 2：在 pom.xml 中显式排除

如果发现有间接依赖，在 `backend/auth-service/pom.xml` 中排除：

```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </exclusion>
        <exclusion>
            <groupId>org.springframework.data</groupId>
            <artifactId>spring-data-redis</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

### 方案 2：使用系统属性排除（临时方案）

在启动命令中添加：

```cmd
mvn -pl auth-service spring-boot:run -Dspring.autoconfigure.exclude=org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration,org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration
```

### 方案 3：升级 Spring Cloud Alibaba 版本

当前版本：
- Spring Boot: 3.2.0
- Spring Cloud: 2023.0.0
- Spring Cloud Alibaba: 2022.0.0.0

可以尝试升级到兼容 Spring Boot 3.2.0 的版本，但需要谨慎测试。

### 方案 4：临时禁用 Nacos Discovery（最后手段）

如果以上方案都不行，可以临时禁用服务注册，先让服务启动起来：

在 `application.yml` 中：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        enabled: false  # 临时禁用
```

## 立即操作

### 步骤 1：检查依赖树

```cmd
cd backend
mvn dependency:tree -pl auth-service > dependency-tree.txt
type dependency-tree.txt | findstr redis
```

### 步骤 2：应用排除

根据依赖树结果，在 `pom.xml` 中添加排除项。

### 步骤 3：清理并重新编译

```cmd
cd backend
mvn clean
mvn install -pl auth-service -DskipTests
```

### 步骤 4：重新启动

```cmd
mvn -pl auth-service spring-boot:run
```

## 验证

启动成功后应该看到：
```
Started AuthServiceApplication in X.XXX seconds
```

而不是 `factoryBeanObjectType` 错误。
