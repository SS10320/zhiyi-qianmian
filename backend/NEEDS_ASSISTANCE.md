# 需要协助的事项

## ✅ 已完成的修复

### 1. 所有服务的启动类已修复
- ✅ `brand-service`: 添加了 `scanBasePackages = "com.zhiyiqianmian.brand"`
- ✅ `auth-service`: 添加了 `scanBasePackages = "com.zhiyiqianmian.auth"`，修复了 `@MapperScan` 导入
- ✅ `translation-service`: 添加了 `scanBasePackages = "com.zhiyiqianmian.translation"`，修复了 `@MapperScan` 导入
- ✅ `gateway`: 添加了 `scanBasePackages = "com.zhiyiqianmian.gateway"`
- ✅ `data-service`: 添加了 `scanBasePackages = "com.zhiyiqianmian.data"`

### 2. 配置类修复
- ✅ `WechatpayProperties`: 将 `@Configuration` 改为 `@Component`

## ⚠️ 需要您协助的事项

### 1. 编译测试（必需）

由于 PowerShell 路径编码问题，无法在当前环境中执行 Maven 编译。**请手动执行以下命令**：

```powershell
# 切换到 backend 目录
cd backend

# 编译所有模块（跳过 data-service，因为它已被注释）
mvn clean compile -DskipTests
```

**预期结果**：应该看到 `BUILD SUCCESS`。

**如果编译失败**，请提供完整的错误日志。

### 2. 启动测试（必需）

修复完成后，请测试各个服务的启动：

```powershell
# 测试 brand-service（这是之前报错的服务）
cd backend
mvn -pl brand-service spring-boot:run

# 如果 brand-service 启动成功，测试其他服务
mvn -pl auth-service spring-boot:run
mvn -pl translation-service spring-boot:run
mvn -pl gateway spring-boot:run
```

**预期结果**：
- 服务应该能够成功启动
- 不应该再出现 `factoryBeanObjectType` 错误
- 服务应该能够注册到 Nacos（如果 Nacos 正在运行）

### 3. Common 模块配置类加载问题（可能需要）

**潜在问题**：由于我们限制了 `scanBasePackages`，`common` 模块的配置类（如 `MyBatisPlusConfig`）可能不会被自动扫描到。

**检查方法**：
1. 启动服务后，检查日志中是否有 MyBatis-Plus 相关的配置加载信息
2. 测试 MyBatis-Plus 的功能（如分页）是否正常工作

**如果需要修复**，可以在启动类中添加：

```java
@SpringBootApplication(
    scanBasePackages = {
        "com.zhiyiqianmian.brand",  // 当前服务包
        "com.zhiyiqianmian.common"   // common 模块包
    }
)
```

或者使用 `@Import` 注解：

```java
@Import(MyBatisPlusConfig.class)
```

**请先测试编译和启动，如果遇到 common 模块配置类加载问题，再告诉我，我会修复。**

### 4. 如果仍有 `factoryBeanObjectType` 错误

如果修复后仍然出现 `factoryBeanObjectType` 错误，请提供：

1. **完整的错误堆栈**（包括完整的异常信息）
2. **错误发生的服务名称**
3. **启动日志的前 100 行**

可能的原因：
- Mapper 接口没有使用 `@Mapper` 注解
- 依赖版本不兼容
- 其他配置类冲突

## 修复总结

### 修复原理

**问题根源**：在多模块 Maven 项目中，Spring Boot 的默认包扫描机制会扫描所有在 classpath 中的类，包括其他服务模块的类。这导致：
- `brand-service` 启动时扫描到 `auth-service` 的配置类
- Spring 容器尝试创建不属于当前服务的 Bean
- 如果这些 Bean 的配置不完整，就会导致 `factoryBeanObjectType` 错误

**解决方案**：通过 `scanBasePackages` 明确限制每个服务只扫描自己的包，避免跨模块扫描。

### 修复的文件列表

1. `backend/brand-service/src/main/java/com/zhiyiqianmian/brand/BrandServiceApplication.java`
2. `backend/auth-service/src/main/java/com/zhiyiqianmian/auth/AuthServiceApplication.java`
3. `backend/auth-service/src/main/java/com/zhiyiqianmian/auth/config/WechatpayProperties.java`
4. `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/TranslationServiceApplication.java`
5. `backend/gateway/src/main/java/com/zhiyiqianmian/gateway/GatewayApplication.java`
6. `backend/data-service/src/main/java/com/zhiyiqianmian/data/DataServiceApplication.java`

## 下一步

1. ✅ 所有启动类已修复
2. ⚠️ **等待您的编译测试结果**
3. ⚠️ **等待您的启动测试结果**
4. 根据测试结果，决定是否需要进一步修复
