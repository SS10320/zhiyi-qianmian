# 脚本使用说明

## 📝 脚本列表

### 1. `start-gateway.ps1` / `start-gateway.cmd`
**功能**：启动 Gateway 服务（完整版，包含检查）

**使用**：
```powershell
.\start-gateway.ps1
```

**特点**：
- 检查 Gateway 是否已在运行
- 检查基础设施服务（Nacos）
- 提供详细提示信息

---

### 2. `start-gateway-simple.ps1`
**功能**：启动 Gateway 服务（简化版，无交互）

**使用**：
```powershell
.\start-gateway-simple.ps1
```

**特点**：
- 无交互提示
- 直接启动 Gateway
- 适合自动化场景

---

### 3. `test-gateway-simple.ps1` / `test-gateway-simple.cmd`
**功能**：测试 Gateway 转发功能（完整版）

**使用**：
```powershell
.\test-gateway-simple.ps1
```

**特点**：
- 检查 Gateway 是否运行
- 测试多个 API 端点
- 提供详细错误信息

---

### 4. `test-gateway.ps1`
**功能**：测试 Gateway 转发功能（简化版，无交互）

**使用**：
```powershell
.\test-gateway.ps1
```

**特点**：
- 无交互提示
- 直接执行测试
- 适合自动化场景

---

## ⚠️ 如果脚本自动跳转或打开浏览器

### 问题原因
可能是 PowerShell 执行策略或系统默认行为导致的。

### 解决方案

#### 方案 1：使用简化版脚本
使用无交互的简化版脚本：
```powershell
.\start-gateway-simple.ps1
.\test-gateway.ps1
```

#### 方案 2：直接使用 Maven 命令
跳过脚本，直接使用 Maven 命令：

**启动 Gateway：**
```powershell
mvn -pl gateway spring-boot:run
```

**测试 Gateway（使用 curl）：**
```powershell
# PowerShell 中
Invoke-WebRequest -Uri http://localhost:8080/api/auth/health -Method GET

# 或使用 curl.exe（如果已安装）
curl.exe http://localhost:8080/api/auth/health
```

#### 方案 3：检查 PowerShell 执行策略
```powershell
Get-ExecutionPolicy
```

如果显示 `Restricted`，需要修改：
```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

---

## 🚀 推荐使用方式

### 快速启动和测试
```powershell
# 1. 启动 Gateway（简化版）
.\start-gateway-simple.ps1

# 2. 在另一个终端测试（简化版）
.\test-gateway.ps1
```

### 手动启动和测试
```powershell
# 1. 启动 Gateway
mvn -pl gateway spring-boot:run

# 2. 在另一个终端测试
Invoke-WebRequest -Uri http://localhost:8080/api/auth/health -Method GET
```

---

## 📋 完整流程示例

```powershell
# 1. 确保在 backend 目录
cd backend

# 2. 启动 Gateway（选择一种方式）
# 方式 A：使用脚本
.\start-gateway-simple.ps1

# 方式 B：直接使用 Maven
mvn -pl gateway spring-boot:run

# 3. 等待 Gateway 启动（看到 "Started GatewayServiceApplication"）

# 4. 在另一个终端测试
cd backend
.\test-gateway.ps1

# 或手动测试
Invoke-WebRequest -Uri http://localhost:8080/api/auth/health -Method GET
```

---

## 🔍 故障排查

### 问题：脚本执行后自动跳转
**解决**：使用简化版脚本或直接使用 Maven 命令

### 问题：PowerShell 提示无法执行脚本
**解决**：修改执行策略（见上方方案 3）

### 问题：Gateway 无法启动
**解决**：
1. 检查 Docker Desktop 是否运行
2. 检查基础设施服务是否启动：`cd ..\docker && docker compose ps`
3. 检查端口 8080 是否被占用

### 问题：测试返回 503
**解决**：auth-service 未启动，这是正常的。如需完整测试，启动 auth-service：
```powershell
mvn -pl auth-service spring-boot:run
```
