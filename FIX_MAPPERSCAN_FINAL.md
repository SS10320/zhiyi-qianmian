# 🔧 最终修复 @MapperScan factoryBeanObjectType 错误

## 问题根源

```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

这个错误发生在 Spring 容器初始化时，在 `FactoryBeanRegistrySupport.getTypeForFactoryBeanFromAttributes` 方法中。

## ✅ 解决方案：移除 @MapperScan

### 原因

1. **所有 Mapper 接口都已使用 @Mapper 注解**
   - `BrandMapper` 使用 `@Mapper`
   - `BrandStyleTemplateMapper` 使用 `@Mapper`
   - `BrandVersionMapper` 使用 `@Mapper`

2. **Spring Boot 会自动扫描 @Mapper 注解**
   - 不需要 `@MapperScan` 也能正常工作
   - 避免 `factoryBeanObjectType` 类型检查问题

3. **MyBatis-Plus 兼容性**
   - MyBatis-Plus 完全兼容 `@Mapper` 注解
   - 不需要额外的 `@MapperScan` 配置

### 修改内容

**文件：** `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java`

**修改前：**
```java
import org.mybatis.spring.annotation.MapperScan;  // ❌ 导致 factoryBeanObjectType 错误

@MapperScan("com.zhiyiqianmian.brand.mapper")
```

**修改后：**
```java
// ✅ 移除 @MapperScan，依赖接口上的 @Mapper 注解
// 所有 Mapper 接口都已使用 @Mapper 注解，Spring Boot 会自动扫描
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

### 3. 检查启动日志

**成功标志：**
```
✅ Started BrandServiceApplication
✅ register finished (Nacos 注册成功)
```

**不应该看到：**
```
❌ Invalid value type for attribute 'factoryBeanObjectType'
❌ Application run failed
```

### 4. 验证 Mapper 是否正常工作

启动成功后，可以测试数据库操作，确认 Mapper 接口能够正常注入和使用。

## 如果仍然需要 @MapperScan

如果移除 `@MapperScan` 后 Mapper 无法正常工作，可以尝试以下配置：

### 方案 1：使用 MyBatis 原生的 @MapperScan（不推荐）

```java
import org.mybatis.spring.annotation.MapperScan;

@MapperScan(basePackages = "com.zhiyiqianmian.brand.mapper")  // 明确指定 basePackages
```

**注意：** 这可能导致 `factoryBeanObjectType` 错误，不推荐。

### 方案 2：在 application.yml 中配置（推荐）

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

然后移除启动类上的 `@MapperScan`，依赖 `@Mapper` 注解。

## 为什么移除 @MapperScan 可以解决问题？

1. **避免类型检查问题**
   - `@MapperScan` 在 Spring Boot 3.x 中可能触发类型检查
   - 移除后避免 `factoryBeanObjectType` 错误

2. **@Mapper 注解足够**
   - Spring Boot 会自动扫描 `@Mapper` 注解的接口
   - MyBatis-Plus 完全支持这种方式

3. **更简洁的配置**
   - 不需要额外的扫描配置
   - 减少配置复杂度

## 相关文件

- ✅ `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java` - 已移除 @MapperScan
- ✅ `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/mapper/*.java` - 所有 Mapper 都使用 @Mapper 注解

## 下一步

1. ✅ 重新编译 brand-service
2. ✅ 启动服务验证
3. ✅ 测试数据库操作，确认 Mapper 正常工作
4. ✅ 如果成功，可以应用到其他服务
