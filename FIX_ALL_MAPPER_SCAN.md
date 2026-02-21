# 🔧 修复所有服务的 @MapperScan 注解

## 问题

所有服务都使用了 MyBatis 原生的 `@MapperScan`，但项目使用的是 MyBatis-Plus，这会导致 `factoryBeanObjectType` 错误。

## ✅ 已修复的服务

### 1. brand-service ✅
- **文件**: `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java`
- **修改**: `org.mybatis.spring.annotation.MapperScan` → `com.baomidou.mybatisplus.annotation.MapperScan`

### 2. auth-service ✅
- **文件**: `backend/auth-service/src/main/java/com/zhiyiqianmian/auth/AuthServiceApplication.java`
- **修改**: `org.mybatis.spring.annotation.MapperScan` → `com.baomidou.mybatisplus.annotation.MapperScan`

### 3. translation-service ✅
- **文件**: `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/TranslationServiceApplication.java`
- **修改**: `org.mybatis.spring.annotation.MapperScan` → `com.baomidou.mybatisplus.annotation.MapperScan`

### 4. data-service ⏸️
- **状态**: 暂时跳过（之前已决定跳过此模块）

## 修改内容

### 修改前（错误）
```java
import org.mybatis.spring.annotation.MapperScan;  // ❌ MyBatis 原生

@MapperScan("com.zhiyiqianmian.xxx.mapper")
```

### 修改后（正确）
```java
import com.baomidou.mybatisplus.annotation.MapperScan;  // ✅ MyBatis-Plus

@MapperScan("com.zhiyiqianmian.xxx.mapper")  // 使用 MyBatis-Plus 的 @MapperScan，避免 factoryBeanObjectType 错误
```

## 验证步骤

### 1. 重新编译所有服务

```cmd
cd backend
mvn clean install -DskipTests -pl '!data-service'
```

### 2. 启动 brand-service

```cmd
start-brand-service.cmd
```

### 3. 检查启动日志

启动成功应该看到：
```
✅ Started BrandServiceApplication
✅ register finished (Nacos 注册成功)
```

**不应该看到：**
```
❌ Invalid value type for attribute 'factoryBeanObjectType'
❌ Application run failed
```

## 为什么会出现这个问题？

1. **MyBatis vs MyBatis-Plus**
   - MyBatis 原生的 `@MapperScan` 在 Spring Boot 3.x 中可能不兼容
   - MyBatis-Plus 的 `@MapperScan` 已经适配了 Spring Boot 3.x

2. **Spring Boot 3.x 类型检查**
   - Spring Boot 3.x 对类型检查更严格
   - 字符串类型的类名不再被接受，必须使用 Class 类型
   - MyBatis-Plus 的 `@MapperScan` 已经适配了这个要求

3. **依赖版本**
   - 项目使用 MyBatis-Plus 3.5.5
   - 应该使用 MyBatis-Plus 的注解，而不是 MyBatis 原生的

## 下一步

1. ✅ 修复所有服务的 `@MapperScan` 注解
2. ✅ 重新编译所有服务
3. ✅ 启动 brand-service 验证修复
4. ✅ 如果成功，可以启动其他服务验证
