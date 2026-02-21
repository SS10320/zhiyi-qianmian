# ✅ 已应用的修复方案

## 问题

`factoryBeanObjectType` 错误仍然存在，导致 auth-service 无法启动。

## 已应用的修复

### 1. 移除 Nacos Config 依赖 ✅
- 在 `pom.xml` 中注释掉了 `spring-cloud-starter-alibaba-nacos-config`

### 2. 排除 Redis 自动配置 ✅
- 在 `AuthServiceApplication.java` 中排除了 Redis 相关自动配置
- 在 `application.yml` 中排除了 Redis 相关自动配置

### 3. 排除 Nacos Discovery 中的 Redis 传递依赖 ✅（新增）

在 `backend/auth-service/pom.xml` 中，为 Nacos Discovery 依赖添加了排除项：

```xml
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    <exclusions>
        <!-- 排除 Redis 相关依赖，避免 factoryBeanObjectType 错误 -->
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </exclusion>
        <exclusion>
            <groupId>org.springframework.data</groupId>
            <artifactId>spring-data-redis</artifactId>
        </exclusion>
        <exclusion>
            <groupId>io.lettuce</groupId>
            <artifactId>lettuce-core</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```

## 下一步操作

### 步骤 1：清理并重新编译

```cmd
cd backend
mvn clean install -pl auth-service -DskipTests
```

### 步骤 2：启动服务

```cmd
mvn -pl auth-service spring-boot:run
```

### 步骤 3：验证

**成功标志：**
- 看到 `Started AuthServiceApplication in X.XXX seconds`
- 没有 `factoryBeanObjectType` 错误
- 端口 8081 在监听

**验证端口：**
```cmd
netstat -an | findstr ":8081"
```

**验证 Nacos 注册：**
- 等待 10-30 秒
- 访问 `http://localhost:8848/nacos`
- 查看"服务列表"，应该看到 `auth-service`

## 如果仍然失败

如果仍然出现 `factoryBeanObjectType` 错误，请：

1. **查看完整依赖树：**
   ```cmd
   cd backend
   mvn dependency:tree -pl auth-service > deps.txt
   type deps.txt | findstr redis
   ```

2. **提供完整错误日志**，特别是堆栈跟踪

3. **考虑临时禁用 Nacos Discovery**（最后手段）：
   ```yaml
   spring:
     cloud:
       nacos:
         discovery:
           enabled: false
   ```
