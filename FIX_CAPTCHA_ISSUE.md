# 验证码问题完整解决方案

## 当前状态
- ✅ 代码已修复
- ✅ 编译成功（BUILD SUCCESS）
- ❌ 服务未运行（8081 端口连接被拒绝）

## 问题原因
auth-service 虽然编译成功，但服务进程没有启动运行。

## 解决步骤

### 方法1：使用启动脚本（推荐）

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup"
.\start-auth-service.cmd
```

**如果脚本提示"服务已在运行"但实际无法连接：**

1. 检查是否有残留进程：
   ```powershell
   Get-NetTCPConnection -LocalPort 8081
   ```

2. 如果有进程占用，停止它：
   ```powershell
   Stop-Process -Id <进程ID>
   ```

3. 然后重新运行启动脚本

### 方法2：手动启动（如果脚本失败）

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\backend"
.\start-auth-service-manual.ps1
```

### 方法3：直接使用 Maven 命令

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\backend"
mvn -pl auth-service spring-boot:run
```

## 验证服务是否启动成功

### 1. 查看启动日志

等待看到以下信息：
```
Started AuthServiceApplication in X.XXX seconds
Tomcat started on port(s): 8081 (http)
```

### 2. 测试健康检查接口

在**另一个** PowerShell 窗口运行：

```powershell
Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health" -Method GET
```

应该返回：
```json
{"code":200,"message":"success","data":"auth-service is running"}
```

### 3. 测试验证码接口

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\backend\auth-service"
.\test-captcha-direct.ps1
```

应该看到 `[OK] 验证码接口正常`

## 如果启动失败

### 检查1：Java 环境
```powershell
java -version
```
应该显示 Java 17 或更高版本

### 检查2：Maven 环境
```powershell
mvn -version
```

### 检查3：数据库连接
确保 MySQL 在端口 3307 运行：
```powershell
Get-NetTCPConnection -LocalPort 3307
```

### 检查4：Nacos 服务发现
确保 Nacos 在端口 8848 运行（可选，如果使用服务发现）

## 启动后的完整流程

1. ✅ **Gateway** (8080) - 必须运行
2. ✅ **Auth Service** (8081) - 必须运行（当前缺失）
3. ✅ **前端** (3000) - 已运行

每个服务需要在**单独的终端窗口**中运行。

## 常见错误

### 错误1：端口被占用
```
Address already in use: bind
```
**解决**：停止占用端口的进程或修改端口配置

### 错误2：数据库连接失败
```
Communications link failure
```
**解决**：确保 MySQL 在运行，检查连接配置

### 错误3：验证码服务初始化失败
```
验证码服务初始化失败
```
**解决**：查看详细错误日志，可能是 kaptcha 库的问题

## 下一步

启动 auth-service 后：
1. 等待服务完全启动（看到 Started 消息）
2. 刷新浏览器注册页面
3. 验证码应该能正常加载
