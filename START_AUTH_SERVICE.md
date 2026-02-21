# 🚀 启动 auth-service 的正确方法

## ⚠️ 重要提示

**必须在项目根目录下运行脚本**，或者在 `backend` 目录下直接运行 Maven 命令。

## 方法 1：使用启动脚本（推荐）

### 从项目根目录运行：

```cmd
restart-auth-service.cmd
```

这个脚本会自动：
1. 切换到 `backend` 目录
2. 清理并编译 `auth-service`
3. 启动服务

## 方法 2：手动执行（如果脚本有问题）

### 步骤 1：切换到 backend 目录

```cmd
cd backend
```

### 步骤 2：清理并编译

```cmd
mvn clean install -pl auth-service -DskipTests
```

### 步骤 3：启动服务

```cmd
mvn -pl auth-service spring-boot:run
```

## ❌ 常见错误

### 错误：`Could not find the selected project in the reactor: auth-service`

**原因：** 在错误的目录下运行了 Maven 命令（比如在 `docker` 目录下）

**解决：** 确保在 `backend` 目录下运行，或者使用项目根目录的脚本

## 验证

启动成功后，应该看到：
```
Started AuthServiceApplication in X.XXX seconds
```

等待 10-30 秒后，访问 Nacos 控制台：
- 地址：`http://localhost:8848/nacos`
- 用户名：`nacos`
- 密码：`nacos`
- 查看"服务列表"，应该能看到 `auth-service`
