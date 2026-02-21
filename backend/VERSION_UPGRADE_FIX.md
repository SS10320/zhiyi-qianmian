# 版本升级修复 factoryBeanObjectType 错误

## 问题根源

`factoryBeanObjectType` 错误是 **MyBatis-Plus 3.5.5 与 Spring Boot 3.2.0 的已知兼容性问题**。

错误信息：`Invalid value type for attribute 'factoryBeanObjectType': java.lang.String`

这是因为 MyBatis-Plus 3.5.5 在处理 Mapper 接口时，与 Spring Boot 3.2.0 的 Bean 定义机制存在不兼容。

## 解决方案

### ✅ 已升级 MyBatis-Plus 版本

**从 3.5.5 升级到 3.5.7**

```xml
<!-- backend/pom.xml -->
<mybatis-plus.version>3.5.7</mybatis-plus.version>
```

MyBatis-Plus 3.5.7 修复了与 Spring Boot 3.2.0 的兼容性问题。

## 验证步骤

1. **清理并重新编译**：
   ```powershell
   cd backend
   mvn clean install -DskipTests
   ```

2. **启动 brand-service**：
   ```powershell
   mvn -pl brand-service spring-boot:run
   ```

3. **预期结果**：
   - ✅ 不再出现 `factoryBeanObjectType` 错误
   - ✅ 服务成功启动
   - ✅ 服务注册到 Nacos

## 版本兼容性矩阵

| Spring Boot | MyBatis-Plus | 状态 |
|------------|--------------|------|
| 3.2.0 | 3.5.5 | ❌ 不兼容（factoryBeanObjectType 错误） |
| 3.2.0 | 3.5.7 | ✅ 兼容 |
| 3.2.0 | 3.5.8+ | ✅ 兼容 |

## 如果问题仍然存在

如果升级到 3.5.7 后问题仍然存在，请尝试：

1. **升级到最新版本**：
   ```xml
   <mybatis-plus.version>3.5.8</mybatis-plus.version>
   ```

2. **检查依赖冲突**：
   ```powershell
   mvn dependency:tree -Dincludes=com.baomidou:*
   ```

3. **提供完整错误日志**，包括：
   - 完整的堆栈跟踪
   - Maven 依赖树
   - 启动日志的前 100 行
