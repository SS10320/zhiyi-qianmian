# 🚀 升级 Spring Cloud Alibaba 指南

## 当前版本

- Spring Boot: 3.2.0
- Spring Cloud: 2023.0.0
- Spring Cloud Alibaba: 2022.0.0.0

## 版本兼容性

### Spring Boot 3.2.0 兼容的 Spring Cloud Alibaba 版本

根据官方文档，Spring Boot 3.2.0 应该使用：
- **Spring Cloud Alibaba: 2023.0.1.0**（推荐）
- 或 **2023.0.0.0**（如果可用）

### 版本对应关系

| Spring Boot | Spring Cloud | Spring Cloud Alibaba |
|------------|--------------|---------------------|
| 3.2.x      | 2023.0.x     | 2023.0.1.0          |
| 3.1.x      | 2022.0.x     | 2022.0.0.0          |
| 3.0.x      | 2022.0.x     | 2022.0.0.0          |

## 升级步骤

### 步骤 1：修改父 POM

编辑 `backend/pom.xml`：

```xml
<properties>
    <spring-boot.version>3.2.0</spring-boot.version>
    <spring-cloud.version>2023.0.0</spring-cloud.version>
    <spring-cloud-alibaba.version>2023.0.1.0</spring-cloud-alibaba.version>  <!-- 修改这里 -->
    <!-- 其他版本保持不变 -->
</properties>
```

### 步骤 2：检查依赖管理

确保在 `<dependencyManagement>` 中有正确的 Spring Cloud Alibaba BOM：

```xml
<dependencyManagement>
    <dependencies>
        <!-- Spring Cloud Alibaba -->
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-alibaba-dependencies</artifactId>
            <version>${spring-cloud-alibaba.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 步骤 3：清理并重新编译

```cmd
cd backend
mvn clean
mvn install -DskipTests
```

### 步骤 4：测试启动

```cmd
mvn -pl auth-service spring-boot:run
```

## 如果 2023.0.1.0 不可用

### 备选方案 1：降级 Spring Boot

如果 Spring Cloud Alibaba 2023.x 版本不可用，可以降级 Spring Boot：

```xml
<properties>
    <spring-boot.version>3.1.5</spring-boot.version>
    <spring-cloud.version>2022.0.4</spring-cloud.version>
    <spring-cloud-alibaba.version>2022.0.0.0</spring-cloud-alibaba.version>
</properties>
```

### 备选方案 2：使用快照版本（不推荐）

如果正式版不可用，可以尝试快照版本：

```xml
<spring-cloud-alibaba.version>2023.0.1.0-SNAPSHOT</spring-cloud-alibaba.version>
```

需要在 `pom.xml` 中添加快照仓库：

```xml
<repositories>
    <repository>
        <id>spring-snapshots</id>
        <url>https://repo.spring.io/snapshot</url>
        <snapshots>
            <enabled>true</enabled>
        </snapshots>
    </repository>
</repositories>
```

## 验证升级

### 1. 检查依赖版本

```cmd
cd backend
mvn dependency:tree -pl auth-service | findstr "spring-cloud-alibaba"
```

应该看到新版本号。

### 2. 启动服务

```cmd
mvn -pl auth-service spring-boot:run
```

### 3. 检查是否还有 factoryBeanObjectType 错误

如果升级后仍然出现，可能需要：
- 检查其他依赖的兼容性
- 或考虑降级 Spring Boot

## 注意事项

1. **备份当前配置**：升级前备份 `pom.xml` 文件
2. **测试所有服务**：升级后测试所有微服务
3. **检查 API 变更**：新版本可能有 API 变更
4. **查看官方文档**：确认版本兼容性

## 官方资源

- Spring Cloud Alibaba 官方文档：https://github.com/alibaba/spring-cloud-alibaba
- 版本发布说明：https://github.com/alibaba/spring-cloud-alibaba/releases
