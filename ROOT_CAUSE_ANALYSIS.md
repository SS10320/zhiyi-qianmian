# 🔍 factoryBeanObjectType 错误根本原因分析

## 错误信息

```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

## 已尝试的修复

1. ✅ 移除 Nacos Config 依赖
2. ✅ 排除 Redis 自动配置（代码和配置）
3. ✅ 在 Nacos Discovery 中排除 Redis 传递依赖

**结果：仍然失败**

## 可能的原因

### 原因 1：版本不兼容（最可能）

**当前版本：**
- Spring Boot: 3.2.0
- Spring Cloud: 2023.0.0
- Spring Cloud Alibaba: 2022.0.0.0

**问题：** Spring Cloud Alibaba 2022.0.0.0 可能不完全兼容 Spring Boot 3.2.0。

**解决方案：**
- 升级 Spring Cloud Alibaba 到 2023.x 版本（如果可用）
- 或降级 Spring Boot 到 3.1.x

### 原因 2：其他依赖间接引入 Redis

可能引入 Redis 的依赖：
- `spring-boot-starter-actuator` - 如果配置了缓存端点
- `spring-boot-starter-web` - 通常不会，但可能
- `mybatis-plus-boot-starter` - 可能引入缓存
- `common` 模块 - 需要检查

### 原因 3：类路径残留

即使排除了依赖，编译后的类可能还在 `target` 目录中。

## 下一步排查

### 步骤 1：完全清理并检查依赖树

```cmd
cd backend
mvn clean
mvn dependency:tree -pl auth-service > deps.txt
type deps.txt | findstr /i redis
```

### 步骤 2：临时禁用 Nacos Discovery

验证是否是 Nacos 导致的问题：

在 `application.yml` 中：
```yaml
spring:
  cloud:
    nacos:
      discovery:
        enabled: false
```

### 步骤 3：检查 common 模块

查看 `backend/common` 模块是否引入了 Redis。

### 步骤 4：使用系统属性强制排除

在启动命令中添加：
```cmd
mvn -pl auth-service spring-boot:run -Dspring.autoconfigure.exclude=org.springframework.boot.autoconfigure.data.redis.*
```

## 最终解决方案

如果以上都不行，考虑：

1. **降级 Spring Boot 到 3.1.5**
2. **或升级 Spring Cloud Alibaba 到兼容版本**
3. **或完全移除 Nacos，使用其他服务发现方案**
