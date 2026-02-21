# 🔧 修复 factoryBeanObjectType 错误

## 问题根源

根据其他AI的建议，`factoryBeanObjectType` 错误的根本原因是：

1. **@MapperScan 注解使用错误**
   - 当前使用：MyBatis 原生的 `org.mybatis.spring.annotation.MapperScan`
   - 应该使用：MyBatis-Plus 的 `com.baomidou.mybatisplus.annotation.MapperScan`

2. **Spring Boot 3.x 类型检查更严格**
   - 如果 `@MapperScan` 使用了 `factoryBean` 参数，必须传 Class 类型，不能传字符串

## 已修复

### ✅ brand-service 启动类

**修改前：**
```java
import org.mybatis.spring.annotation.MapperScan;

@MapperScan("com.zhiyiqianmian.brand.mapper")
```

**修改后：**
```java
import com.baomidou.mybatisplus.annotation.MapperScan;

@MapperScan("com.zhiyiqianmian.brand.mapper")  // 使用 MyBatis-Plus 的 @MapperScan
```

## 验证步骤

### 1. 重新编译 brand-service

```cmd
cd backend
mvn clean install -pl brand-service -DskipTests
```

### 2. 启动 brand-service

```cmd
mvn -pl brand-service spring-boot:run
```

或使用脚本：

```cmd
start-brand-service.cmd
```

### 3. 检查启动日志

查找以下成功信息：
- ✅ `Started BrandServiceApplication`
- ✅ `register finished` (Nacos 注册成功)
- ❌ 不应该看到 `factoryBeanObjectType` 错误

### 4. 验证服务

```cmd
# 检查端口
netstat -an | findstr ":8083"

# 测试健康检查
curl http://localhost:8083/api/brand/health

# 通过 Gateway 测试
curl http://localhost:8080/api/brand/health
```

## 依赖版本检查

当前配置：
- Spring Boot: 3.2.0 ✅
- Spring Cloud Alibaba: 2023.0.1.0 ✅
- MyBatis-Plus: 3.5.5 ✅ (≥ 3.5.3.1，兼容 Spring Boot 3.x)

## 其他服务检查

如果其他服务也出现类似问题，请检查并修复：

- `auth-service`: 使用 MyBatis 原生的 `@MapperScan`（如果出现问题，也需要修复）
- `translation-service`: 使用 MyBatis 原生的 `@MapperScan`（如果出现问题，也需要修复）

## 注意事项

1. **MyBatis-Plus 的 @MapperScan 与 MyBatis 原生的兼容性**
   - MyBatis-Plus 的 `@MapperScan` 完全兼容 MyBatis 原生的功能
   - 但提供了更好的 Spring Boot 3.x 支持

2. **如果仍然出现错误**
   - 检查是否有其他依赖冲突
   - 检查 MyBatis-Plus 版本是否与 Spring Boot 3.2.0 兼容
   - 查看完整的错误堆栈信息
