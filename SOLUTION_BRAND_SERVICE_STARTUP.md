# 🔧 brand-service 启动问题完整解决方案

## 问题总结

根据其他AI的建议和当前代码分析，`factoryBeanObjectType` 错误的可能原因：

1. **@MapperScan 注解配置问题**（如果使用了 `factoryBean` 参数）
2. **依赖版本不兼容**
3. **Spring Boot 3.x 类型检查更严格**

## 当前配置状态

### ✅ 已确认正确的配置

1. **@MapperScan 注解**
   - 使用 MyBatis 原生的 `@MapperScan`（`org.mybatis.spring.annotation.MapperScan`）
   - **不**使用 `factoryBean` 参数（避免类型问题）
   - MyBatis-Plus 会自动处理 Mapper 扫描

2. **依赖版本**
   - Spring Boot: 3.2.0 ✅
   - Spring Cloud: 2023.0.0 ✅
   - Spring Cloud Alibaba: 2023.0.1.0 ✅
   - MyBatis-Plus: 3.5.5 ✅

3. **Redis 排除**
   - 已排除所有 Redis 自动配置
   - 已排除 Nacos Discovery 中的 Redis 传递依赖

## 如果仍然出现 factoryBeanObjectType 错误

### 方案 1：检查是否有其他配置使用了 factoryBean

搜索项目中是否有其他地方使用了 `factoryBean` 参数：

```bash
grep -r "factoryBean" backend/brand-service/
```

### 方案 2：清理并重新编译

```cmd
cd backend
mvn clean
mvn clean install -pl brand-service -DskipTests
```

### 方案 3：检查 IDE 缓存

如果使用 IDE（如 IntelliJ IDEA）：
1. File → Invalidate Caches / Restart
2. 重新导入 Maven 项目

### 方案 4：检查启动日志

启动时添加 `-X` 参数查看详细日志：

```cmd
mvn -pl brand-service spring-boot:run -X
```

查找 `factoryBeanObjectType` 相关的错误堆栈，定位具体是哪个 Bean 出现问题。

## 验证步骤

### 1. 编译检查

```cmd
cd backend
mvn clean compile -pl brand-service
```

如果没有编译错误，继续下一步。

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
Started BrandServiceApplication in X.XXX seconds
register finished (Nacos 注册成功)
```

**失败标志：**
```
Invalid value type for attribute 'factoryBeanObjectType'
```

### 4. 验证服务

```cmd
# 检查端口
netstat -an | findstr ":8083"

# 测试健康检查
curl http://localhost:8083/api/brand/health

# 检查 Nacos 注册
# 访问 http://localhost:8848/nacos
```

## 如果问题仍然存在

请提供以下信息：

1. **完整的启动日志**（从启动开始到错误发生）
2. **Maven 依赖树**：
   ```cmd
   mvn dependency:tree -pl brand-service > deps.txt
   ```
3. **错误堆栈**（包含 `factoryBeanObjectType` 的完整堆栈）

## 参考文档

- [FIX_FACTORY_BEAN_OBJECT_TYPE.md](./FIX_FACTORY_BEAN_OBJECT_TYPE.md) - 详细的错误修复指南
- [FIX_BRAND_SERVICE_ROUTING.md](./FIX_BRAND_SERVICE_ROUTING.md) - 路由配置修复指南
