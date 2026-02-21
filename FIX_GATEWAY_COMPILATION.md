# ✅ 修复 Gateway 编译错误

## 问题

升级 Spring Cloud Alibaba 后，gateway 模块编译失败，出现以下错误：

1. `JwtUtil.java` - `parserBuilder()` 方法找不到
2. `LoggingFilter.java` - `getMethodValue()` 方法找不到
3. `RateLimitFilter.java` - Redis execute 方法签名不匹配

## 已修复

### 1. JwtUtil.java - JWT API 更新

**问题：** JWT 0.12.x 版本 API 变更

**修复：** 使用新版本 API

```java
// 旧版本 (0.9.x)
Jwts.parserBuilder()
    .setSigningKey(getSigningKey())
    .build()
    .parseClaimsJws(token)
    .getBody();

// 新版本 (0.12.x)
Jwts.parser()
    .verifyWith(getSigningKey())
    .build()
    .parseSignedClaims(token)
    .getPayload();
```

### 2. LoggingFilter.java - Spring WebFlux API 更新

**问题：** `getMethodValue()` 方法已移除

**修复：** 使用 `getMethod().name()`

```java
// 旧版本
String method = exchange.getRequest().getMethodValue();

// 新版本
String method = exchange.getRequest().getMethod() != null ? 
        exchange.getRequest().getMethod().name() : "UNKNOWN";
```

### 3. RateLimitFilter.java - ReactiveRedisTemplate API

**问题：** execute 方法参数顺序或类型不匹配

**修复：** 使用正确的参数顺序

```java
// 修复后的调用
return redisTemplate.execute(script, keys, String.valueOf(limit), String.valueOf(window))
```

## 下一步

### 重新编译

```cmd
cd backend
mvn clean install -DskipTests
```

### 如果编译成功，测试启动

```cmd
mvn -pl gateway spring-boot:run
```

## 注意事项

- JWT 0.12.x 版本 API 与 0.9.x 有很大差异
- Spring WebFlux 在 Spring Boot 3.x 中 API 有更新
- ReactiveRedisTemplate 的 execute 方法需要正确的参数类型和顺序
