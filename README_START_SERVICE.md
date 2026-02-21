# 🚀 启动 auth-service 完整指南

## ⚠️ 重要：必须在项目根目录运行脚本

所有启动脚本都**必须在项目根目录**下运行，脚本会自动切换到正确的目录。

## 快速启动

### 方法 1：使用修复脚本（推荐）

在项目根目录下运行：

```cmd
FIX_START_AUTH_SERVICE.cmd
```

这个脚本会：
1. ✅ 自动切换到正确的目录
2. ✅ 清理并编译 auth-service
3. ✅ 启动服务并显示详细日志

### 方法 2：使用之前的脚本

```cmd
restart-auth-service.cmd
```

或

```cmd
start-auth-with-logs.cmd
```

## 手动启动（如果脚本有问题）

### 步骤 1：打开 CMD 或 PowerShell

### 步骤 2：切换到项目根目录

```cmd
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup"
```

### 步骤 3：切换到 backend 目录

```cmd
cd backend
```

### 步骤 4：编译

```cmd
mvn clean install -pl auth-service -DskipTests
```

### 步骤 5：启动

```cmd
mvn -pl auth-service spring-boot:run
```

## 验证启动成功

### 1. 查看启动日志

寻找以下信息：

**✅ 成功标志：**
```
Started AuthServiceApplication in X.XXX seconds
```

**❌ 错误标志：**
- `factoryBeanObjectType` - Redis 冲突（应该已解决）
- `Fail to connect server` - Nacos 连接失败
- `Port 8081 is already in use` - 端口被占用

### 2. 检查端口

```cmd
netstat -an | findstr ":8081"
```

应该看到 `LISTENING` 状态

### 3. 检查 Nacos

1. 访问：`http://localhost:8848/nacos`
2. 用户名：`nacos`，密码：`nacos`
3. 进入"服务管理" -> "服务列表"
4. 等待 10-30 秒后刷新，应该看到 `auth-service`

## 常见问题

### Q: 提示"找不到 backend 目录"

**A:** 说明不在项目根目录。请：
1. 确认你在项目根目录（包含 `backend`、`docker` 等文件夹的目录）
2. 或者使用完整路径运行脚本

### Q: 提示"Could not find the selected project in the reactor"

**A:** 说明在错误的目录下运行了 Maven 命令。请：
1. 确保在 `backend` 目录下运行 Maven 命令
2. 或使用项目根目录的脚本

### Q: 服务启动但 Nacos 中看不到

**A:** 可能原因：
1. **注册延迟** - 等待 30 秒后刷新
2. **Nacos 连接失败** - 查看启动日志中的连接错误
3. **配置错误** - 检查 `application.yml` 中的 Nacos 配置

## 下一步

请运行 `FIX_START_AUTH_SERVICE.cmd`，然后把启动日志（特别是错误信息）发给我。
