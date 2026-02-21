# 修复 factoryBeanObjectType 错误

## 问题分析

即使添加了 `scanBasePackages` 限制，`brand-service` 仍然出现 `factoryBeanObjectType` 错误。

**根本原因**：
1. 虽然限制了 `scanBasePackages`，但 `common` 模块的配置类（如 `MyBatisPlusConfig`）没有被加载
2. `brand-service` 缺少 `@MapperScan` 注解，虽然 Mapper 接口有 `@Mapper` 注解，但在某些情况下 Spring Boot 的自动扫描可能不够
3. MyBatis 的 `MapperFactoryBean` 在处理 Mapper 接口时需要正确的配置上下文

## 解决方案

### 1. 添加 `@MapperScan` 注解
为所有使用 MyBatis 的服务添加 `@MapperScan` 注解，明确指定 Mapper 扫描路径。

### 2. 在 `scanBasePackages` 中包含 `common` 模块
确保 `common` 模块的配置类（如 `MyBatisPlusConfig`）能被正确加载。

## 修复内容

### ✅ brand-service
- ✅ 添加 `@MapperScan("com.zhiyiqianmian.brand.mapper")`
- ✅ 在 `scanBasePackages` 中包含 `"com.zhiyiqianmian.common"`

### ✅ auth-service
- ✅ 已有 `@MapperScan("com.zhiyiqianmian.auth.mapper")`
- ✅ 在 `scanBasePackages` 中包含 `"com.zhiyiqianmian.common"`

### ✅ translation-service
- ✅ 已有 `@MapperScan("com.zhiyiqianmian.translation.mapper")`
- ✅ 在 `scanBasePackages` 中包含 `"com.zhiyiqianmian.common"`

### ✅ data-service
- ✅ 已有 `@MapperScan("com.zhiyiqianmian.data.mapper")`
- ✅ 在 `scanBasePackages` 中包含 `"com.zhiyiqianmian.common"`

### ✅ gateway
- ✅ 不依赖 `common` 模块，无需修改

## 修复后的代码示例

### BrandServiceApplication.java
```java
@SpringBootApplication(
    exclude = {
        RedisAutoConfiguration.class,
        RedisReactiveAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        CacheAutoConfiguration.class
    },
    scanBasePackages = {
        "com.zhiyiqianmian.brand",    // 当前服务包
        "com.zhiyiqianmian.common"    // common 模块包，确保配置类能被加载
    }
)
@EnableDiscoveryClient
@MapperScan("com.zhiyiqianmian.brand.mapper")  // 明确指定 Mapper 扫描路径
public class BrandServiceApplication {
    // ...
}
```

## 为什么需要包含 common 模块？

1. **配置类加载**：`common` 模块包含 `MyBatisPlusConfig` 等配置类，这些配置类需要被 Spring 容器加载
2. **Bean 定义**：`common` 模块的配置类定义了 MyBatis-Plus 的拦截器等 Bean
3. **依赖注入**：服务需要使用 `common` 模块提供的工具类和配置

## 为什么需要 @MapperScan？

虽然 Mapper 接口使用了 `@Mapper` 注解，但在以下情况下，Spring Boot 的自动扫描可能不够：
1. 包扫描范围受限时（如使用 `scanBasePackages`）
2. MyBatis 版本或 Spring Boot 版本的特殊行为
3. 多模块项目的复杂依赖关系

使用 `@MapperScan` 可以明确告诉 Spring 在哪里查找 Mapper 接口，避免自动扫描的不确定性。

## 测试步骤

1. **编译测试**：
   ```powershell
   cd backend
   mvn clean compile -DskipTests
   ```

2. **启动 brand-service**：
   ```powershell
   mvn -pl brand-service spring-boot:run
   ```

3. **验证**：
   - 应该不再出现 `factoryBeanObjectType` 错误
   - 服务应该能够成功启动
   - 服务应该能够注册到 Nacos

## 如果问题仍然存在

如果修复后仍然出现错误，请检查：

1. **依赖版本**：
   - Spring Boot: 3.2.0
   - Spring Cloud: 2023.0.0
   - Spring Cloud Alibaba: 2023.0.1.0
   - MyBatis-Plus: 3.5.5

2. **Mapper 接口**：
   - 确保所有 Mapper 接口都使用了 `@Mapper` 注解
   - 确保 `@MapperScan` 的路径正确

3. **配置类**：
   - 检查 `common` 模块的配置类是否被正确加载
   - 检查是否有其他配置类冲突

4. **提供完整错误日志**：
   - 包括完整的堆栈跟踪
   - 包括启动日志的前 100 行
