# Gateway 服务启动指南

## 🚀 快速启动

### 1. 确保基础设施服务已启动

```bash
cd docker
docker compose ps
```

确认 MySQL、Redis、Nacos 都在运行。

### 2. 启动 Gateway 服务

在 `backend` 目录运行：

```bash
mvn -pl gateway spring-boot:run
```

等待看到以下日志表示启动成功：
```
Started GatewayServiceApplication in X.XXX seconds
```

### 3. 验证 Gateway 已注册到 Nacos

访问 Nacos 控制台：`http://localhost:8848/nacos`
- 用户名：`nacos`
- 密码：`nacos`

在 **服务管理** → **服务列表** 中确认 `gateway-service` 已注册。

---

## 🧪 测试 Gateway

### 方法 1：使用测试脚本（推荐）

在 `backend` 目录运行：

**PowerShell:**
```powershell
.\test-gateway-simple.ps1
```

**CMD:**
```cmd
.\test-gateway-simple.cmd
```

### 方法 2：使用 curl（PowerShell）

```powershell
# 注意：PowerShell 的 curl 是 Invoke-WebRequest 的别名
# 如果遇到问题，使用以下方式：

# 方式 A：使用 Invoke-WebRequest
Invoke-WebRequest -Uri http://localhost:8080/api/auth/health -Method GET

# 方式 B：使用 curl.exe（如果已安装）
curl.exe http://localhost:8080/api/auth/health
```

### 方法 3：使用浏览器

访问：`http://localhost:8080/api/auth/health`

---

## ⚠️ 常见问题

### 问题 1：无法连接到 localhost:8080

**原因**：Gateway 服务未启动

**解决方案**：
1. 检查是否有 Gateway 进程在运行
2. 启动 Gateway：`cd backend && mvn -pl gateway spring-boot:run`
3. 等待启动完成（看到 "Started GatewayServiceApplication"）

### 问题 2：503 Service Unavailable

**原因**：Gateway 已启动，但 auth-service 未启动或未注册到 Nacos

**解决方案**：
1. 启动 auth-service：`cd backend && mvn -pl auth-service spring-boot:run`
2. 等待服务注册到 Nacos（约 10-30 秒）
3. 在 Nacos 控制台确认 `auth-service` 已注册
4. 重新测试

### 问题 3：404 Not Found

**原因**：路由配置不匹配

**解决方案**：
1. 检查 Gateway 配置：`backend/gateway/src/main/resources/application.yml`
2. 确认路由配置正确
3. 重启 Gateway 服务

---

## 📋 完整测试流程

1. **启动基础设施**
   ```bash
   cd docker
   docker compose up -d
   ```

2. **启动 Gateway**
   ```bash
   cd backend
   mvn -pl gateway spring-boot:run
   ```
   等待启动完成

3. **验证 Nacos 注册**
   - 访问 `http://localhost:8848/nacos`
   - 确认 `gateway-service` 已注册

4. **启动 auth-service**（可选，用于完整测试）
   ```bash
   cd backend
   # 在另一个终端窗口运行
   mvn -pl auth-service spring-boot:run
   ```

5. **运行测试**
   ```bash
   cd backend
   .\test-gateway-simple.ps1
   ```

---

## 🔍 检查服务状态

### 检查端口占用

**PowerShell:**
```powershell
netstat -an | Select-String ":8080"
```

**CMD:**
```cmd
netstat -an | findstr :8080
```

如果看到 `LISTENING`，说明 Gateway 正在运行。

### 检查进程

**PowerShell:**
```powershell
Get-Process | Where-Object {$_.ProcessName -like "*java*"}
```

**CMD:**
```cmd
tasklist | findstr java
```

---

## 📝 测试用例

- [ ] Gateway 根路径返回 404（正常）
- [ ] Gateway 转发 `/api/auth/health` 到 auth-service
- [ ] Gateway 转发 `/api/auth/captcha` 到 auth-service
- [ ] Nacos 控制台显示 gateway-service 已注册
- [ ] Nacos 控制台显示 auth-service 已注册（如果已启动）
