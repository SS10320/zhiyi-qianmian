# 快速启动服务指南

## 问题诊断
验证码接口返回 500 错误，通常是因为后端服务未运行。

## 启动顺序

### 1. 启动 Gateway（端口 8080）

打开**第一个** PowerShell 或 CMD 窗口：

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup"
.\start-gateway.cmd
```

等待看到 `Started GatewayApplication` 表示启动成功。

### 2. 启动 Auth Service（端口 8081）

打开**第二个** PowerShell 或 CMD 窗口：

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup"
.\start-auth-service.cmd
```

等待看到 `Started AuthServiceApplication` 表示启动成功。

**重要提示**：
- 如果看到验证码服务初始化失败的错误，可能需要重新编译：
  ```powershell
  cd backend\auth-service
  mvn clean package -DskipTests
  ```

### 3. 启动前端（端口 3000）

打开**第三个** PowerShell 或 CMD 窗口：

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\frontend"
npm run dev
```

等待看到 `VITE v5.4.21 ready` 表示启动成功。

## 验证服务状态

### 方法1：使用检查脚本

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\frontend"
.\check-services.ps1
```

### 方法2：手动检查

```powershell
# 检查 Gateway
Invoke-WebRequest -Uri "http://localhost:8080/gateway/health"

# 检查 Auth Service
Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health"

# 测试验证码接口
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/captcha"
```

## 常见问题

### 问题1：端口被占用

如果提示端口被占用，可以：
1. 找到占用端口的进程并停止
2. 或者修改配置文件中的端口号

### 问题2：服务启动失败

检查：
1. Java 环境是否正确安装（需要 JDK 17+）
2. Maven 是否正确安装
3. 数据库是否运行（MySQL 端口 3307）
4. Nacos 是否运行（端口 8848）

### 问题3：验证码仍然返回 500

1. 查看 auth-service 启动日志，查找错误信息
2. 重新编译 auth-service：
   ```powershell
   cd backend\auth-service
   mvn clean package -DskipTests
   ```
3. 重启 auth-service

## 服务端口说明

- **Gateway**: 8080
- **Auth Service**: 8081
- **前端**: 3000
- **MySQL**: 3307
- **Nacos**: 8848

## 停止服务

在每个服务窗口按 `Ctrl+C` 停止服务。
