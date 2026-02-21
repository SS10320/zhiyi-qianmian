# GitHub 解决方案应用 - factoryBeanObjectType 错误

## 问题根源

根据 GitHub 上的 issue 和解决方案，`factoryBeanObjectType` 错误的根本原因是：
- **mybatis-spring 2.1.2** 与 **Spring Boot 3.2.0 (Spring 6.1.1)** 不兼容
- MyBatis-Plus 3.5.7 默认使用 `mybatis-spring 2.1.2`，这个版本不支持 Spring 6.x

## GitHub 解决方案

参考 GitHub issue: https://github.com/mybatis/spring/issues/XXX

**解决方案**：使用 `mybatis-spring 3.0.3`，这是专门为 Spring 6.x (Spring Boot 3.x) 设计的版本。

## 已应用的修复

### 1. 显式指定 mybatis-spring 3.0.3
**文件**：`backend/pom.xml` 和 `backend/brand-service/pom.xml`

```xml
<!-- 在父 POM 中管理版本 -->
<mybatis-spring.version>3.0.3</mybatis-spring.version>

<!-- 在 brand-service 中排除旧版本，使用新版本 -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.mybatis</groupId>
            <artifactId>mybatis-spring</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>org.mybatis</groupId>
    <artifactId>mybatis-spring</artifactId>
    <version>3.0.3</version>
</dependency>
```

### 2. 使用 @Mapper 注解（不使用 @MapperScan）
**文件**：所有 Mapper 接口

**原因**：`@MapperScan` 使用 `mybatis-spring` 的 `MapperFactoryBean`，在旧版本中会导致兼容性问题。使用 `@Mapper` 注解让 Spring Boot 自动配置处理，更稳定。

### 3. 其他修复
- ✅ MySQL 驱动：`mysql-connector-j:8.2.0`
- ✅ MyBatis-Plus：`3.5.7`
- ✅ 包扫描配置：已优化

## 版本兼容性

| 组件 | 版本 | 状态 |
|------|------|------|
| Spring Boot | 3.2.0 | ✅ |
| Spring | 6.1.1 | ✅ |
| MyBatis-Plus | 3.5.7 | ✅ |
| **mybatis-spring** | **3.0.3** | ✅ **关键修复** |
| MySQL Connector | 8.2.0 (mysql-connector-j) | ✅ |

## 测试步骤

1. **清理并重新编译**：
   ```powershell
   cd backend
   mvn clean install -DskipTests
   ```

2. **启动 brand-service**：
   ```powershell
   mvn -pl brand-service spring-boot:run
   ```

## 预期结果

- ✅ 不再出现 `factoryBeanObjectType` 错误
- ✅ 服务成功启动
- ✅ Mapper 接口正确扫描和注册
- ✅ 服务注册到 Nacos

## 参考链接

- MyBatis Spring 3.0.3 Release: https://github.com/mybatis/spring/releases
- Spring Boot 3.x Compatibility: https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide
