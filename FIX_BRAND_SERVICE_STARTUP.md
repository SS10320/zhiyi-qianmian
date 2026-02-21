# 🔧 修复 brand-service 启动问题

## 问题分析

根据错误日志和 AI 建议，核心问题是：

```
java.lang.IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType': java.lang.String
```

### 根本原因

1. **@MapperScan 注解问题**
   - ✅ 已修复：使用 MyBatis 原生的 `@MapperScan`（MyBatis-Plus 基于 MyBatis）
   - ✅ 已确认：没有使用 `factoryBean` 属性（避免类型错误）

2. **依赖版本兼容性**
   - ✅ Spring Boot: 3.2.0
   - ✅ Spring Cloud: 2023.0.0
   - ✅ Spring Cloud Alibaba: 2023.0.1.0（已升级，兼容 Spring Boot 3.x）
   - ✅ MyBatis-Plus: 3.5.5（≥ 3.5.3.1，兼容）

3. **Redis 依赖冲突**
   - ✅ 已排除：Nacos Discovery 中的 Redis 依赖
   - ✅ 已排除：Redis 自动配置类

## 已修复内容

### 1. 修复 @MapperScan 导入

**文件：** `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java`

```java
// ✅ 正确：使用 MyBatis 原生的 @MapperScan
import org.mybatis.spring.annotation.MapperScan;

@MapperScan("com.zhiyiqianmian.brand.mapper")
```

### 2. 修复 Controller 路径

**文件：** `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/controller/BrandController.java`

```java
// ✅ 修改：从 /brand 改为 /api/brand，与 Gateway 路由匹配
@RequestMapping("/api/brand")
```

### 3. 添加健康检查端点

```java
@GetMapping("/health")
public Result<String> health() {
    return Result.success("brand-service is running");
}
```

## 验证步骤

### 1. 重新编译

```cmd
cd backend
mvn clean install -pl brand-service -DskipTests
```

**预期输出：**
```
[INFO] BUILD SUCCESS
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
✓ Started BrandServiceApplication
✓ register finished (Nacos 注册成功)
```

**不应该看到：**
```
✗ IllegalArgumentException: Invalid value type for attribute 'factoryBeanObjectType'
✗ Application run failed
```

### 4. 验证服务

#### 检查端口

```cmd
netstat -an | findstr ":8083"
```

**预期：** 看到 `LISTENING` 状态

#### 检查 Nacos 注册

访问 `http://localhost:8848/nacos`，查看"服务列表"：
- ✅ gateway-service
- ✅ brand-service（如果启动成功）

#### 测试健康检查

**直接访问：**
```bash
curl http://localhost:8083/api/brand/health
```

**通过 Gateway：**
```bash
curl http://localhost:8080/api/brand/health
```

**预期响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": "brand-service is running"
}
```

## 如果仍然失败

### 检查 1：查看完整错误日志

启动时添加 `-e` 参数查看详细错误：

```cmd
mvn -pl brand-service spring-boot:run -e
```

### 检查 2：确认依赖版本

```cmd
cd backend
mvn dependency:tree -pl brand-service | findstr "mybatis\|nacos"
```

### 检查 3：排除更多自动配置

如果仍然有 Redis 相关错误，可以在 `application.yml` 中添加：

```yaml
spring:
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration
      - org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration
      # 如果还有问题，可以尝试排除 MyBatis 自动配置
      # - org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration
```

### 检查 4：确认数据库连接

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/zhiyi_qianmian?...
    username: root
    password: rt10320A@
```

确认：
- ✅ MySQL 运行在端口 3307
- ✅ 数据库 `zhiyi_qianmian` 存在
- ✅ 用户名和密码正确

## 相关文件

- ✅ `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java` - 已修复
- ✅ `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/controller/BrandController.java` - 已修复路径
- ✅ `backend/brand-service/src/main/resources/application.yml` - 配置正确
- ✅ `backend/brand-service/pom.xml` - 依赖正确

## 下一步

1. ✅ 重新编译 brand-service
2. ✅ 启动 brand-service
3. ✅ 验证服务注册
4. ✅ 测试 Gateway 路由
5. ✅ 检查 Gateway 日志中的路由处理记录
