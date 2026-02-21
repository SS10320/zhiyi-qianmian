# 🔧 brand-service factoryBeanObjectType 错误完整解决方案

## 问题描述

```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

## 已实施的修复

### ✅ 修复 1: @MapperScan 注解优化

**修改前：**
```java
@MapperScan("com.zhiyiqianmian.brand.mapper")
```

**修改后：**
```java
@MapperScan(basePackages = "com.zhiyiqianmian.brand.mapper")  // 明确指定 basePackages
```

这样可以避免 Spring Boot 3.x 的类型推断问题。

### ✅ 修复 2: Controller 路径修复

- `BrandController`: `/brand` → `/api/brand`
- `BrandTemplateController`: `/brand/template` → `/api/brand/template`
- 添加了 `/health` 端点

## 如果问题仍然存在

### 方案 A: 移除 @MapperScan，使用 @Mapper 注解

由于所有 Mapper 接口都已经使用了 `@Mapper` 注解，可以尝试移除 `@MapperScan`：

```java
// BrandServiceApplication.java
@SpringBootApplication(exclude = {
        RedisAutoConfiguration.class,
        RedisReactiveAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        CacheAutoConfiguration.class
})
@EnableDiscoveryClient
// 移除 @MapperScan，依赖接口上的 @Mapper 注解
public class BrandServiceApplication {
    // ...
}
```

### 方案 B: 在 application.yml 中配置扫描路径

如果移除 @MapperScan 后仍有问题，可以在 `application.yml` 中添加：

```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.zhiyiqianmian.brand.entity
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      id-type: auto
```

### 方案 C: 检查依赖冲突

运行以下命令检查依赖树：

```cmd
cd backend
mvn dependency:tree -pl brand-service > brand-deps.txt
```

查找是否有多个 MyBatis 或 MyBatis-Plus 版本。

### 方案 D: 清理并重新编译

```cmd
cd backend
mvn clean
mvn install -pl brand-service -DskipTests
```

## 验证步骤

### 1. 重新编译

```cmd
cd backend
mvn clean install -pl brand-service -DskipTests
```

### 2. 启动服务

```cmd
mvn -pl brand-service spring-boot:run
```

或使用脚本：

```cmd
start-brand-service.cmd
```

### 3. 检查启动日志

**成功标志：**
```
✓ Started BrandServiceApplication in X seconds
✓ register finished (Nacos 注册成功)
```

**失败标志：**
```
✗ factoryBeanObjectType 错误
✗ 其他 Spring 容器初始化错误
```

### 4. 验证服务

```cmd
# 检查端口
netstat -an | findstr ":8083"

# 测试健康检查（直接访问）
curl http://localhost:8083/api/brand/health

# 测试 Gateway 路由
curl http://localhost:8080/api/brand/health
```

## 当前配置状态

### 依赖版本
- ✅ Spring Boot: 3.2.0
- ✅ Spring Cloud: 2023.0.0
- ✅ Spring Cloud Alibaba: 2023.0.1.0
- ✅ MyBatis-Plus: 3.5.5

### Mapper 配置
- ✅ 所有 Mapper 接口都使用了 `@Mapper` 注解
- ✅ `@MapperScan` 已优化为明确指定 `basePackages`
- ✅ `application.yml` 中已配置 MyBatis-Plus

### Redis 排除
- ✅ 已排除所有 Redis 自动配置
- ✅ Nacos Discovery 已排除 Redis 依赖

## 下一步

1. ✅ 修复 @MapperScan 注解
2. ✅ 修复 Controller 路径
3. ⏳ 重新编译并启动
4. ⏳ 如果仍有问题，尝试方案 A（移除 @MapperScan）

## 相关文件

- `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java`
- `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/controller/BrandController.java`
- `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/mapper/*.java`
- `backend/brand-service/pom.xml`
