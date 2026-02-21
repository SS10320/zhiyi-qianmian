# 🚀 快速启动指南（从项目根目录）

## 📍 重要提示

**所有命令都可以从项目根目录运行**，脚本会自动切换到正确的目录。

---

## 第一步：启动 Docker Desktop

1. 打开 **Docker Desktop** 应用
2. 等待 Docker Desktop 完全启动
3. 验证 Docker 是否运行：
   ```powershell
   docker info
   ```

---

## 第二步：启动基础设施服务

在项目根目录运行：

```powershell
cd docker
docker compose up -d
```

等待所有服务启动（约 30-60 秒），然后验证：

```powershell
docker compose ps
```

应该看到以下服务都在运行：
- `mysql-server` - 状态：`Up`
- `redis-server` - 状态：`Up`
- `nacos-server` - 状态：`Up`

---

## 第三步：启动 Gateway 服务

### 方式 A：从项目根目录运行（推荐）

```powershell
.\start-gateway.ps1
```

脚本会自动切换到 `backend` 目录并启动 Gateway。

### 方式 B：手动切换到 backend 目录

```powershell
cd backend
mvn -pl gateway spring-boot:run
```

### 方式 C：使用 backend 目录中的脚本

```powershell
cd backend
.\start-gateway-simple.ps1
```

---

## 第四步：验证 Gateway 已注册到 Nacos

1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 登录：用户名 `nacos`，密码 `nacos`
3. 进入 **服务管理** → **服务列表**
4. 确认 `gateway-service` 已注册

---

## 第五步：测试 Gateway 转发

### 方式 A：从项目根目录运行（推荐）

```powershell
.\test-gateway.ps1
```

### 方式 B：手动测试

```powershell
# PowerShell 中
Invoke-WebRequest -Uri http://localhost:8080/api/auth/health -Method GET

# 或使用 curl.exe（如果已安装）
curl.exe http://localhost:8080/api/auth/health
```

### 方式 C：使用浏览器

访问：`http://localhost:8080/api/auth/health`

---

## ⚠️ 常见错误解决

### 错误 1：`Could not find the selected project in the reactor: gateway`

**原因**：在错误的目录运行了 `mvn -pl gateway` 命令

**解决方案**：
1. 确保在 `backend` 目录运行，或
2. 使用项目根目录的脚本：`.\start-gateway.ps1`（会自动切换目录）

### 错误 2：Docker Desktop 未运行

**解决方案**：
1. 启动 Docker Desktop
2. 等待完全启动
3. 运行 `docker info` 验证

### 错误 3：Gateway 无法连接到 Nacos

**解决方案**：
1. 检查 Nacos 是否运行：`cd docker && docker compose ps`
2. 访问 Nacos 控制台：`http://localhost:8848/nacos`
3. 如果无法访问，检查 Nacos 日志：`docker compose logs nacos`

### 错误 4：测试返回 503

**原因**：auth-service 未启动或未注册到 Nacos

**解决方案**：
1. 启动 auth-service：
   ```powershell
   cd backend
   mvn -pl auth-service spring-boot:run
   ```
2. 等待服务注册（约 10-30 秒）
3. 在 Nacos 控制台确认 `auth-service` 已注册
4. 重新测试

---

## 📋 完整启动顺序

```powershell
# 1. 启动 Docker Desktop（手动）

# 2. 启动基础设施
cd docker
docker compose up -d

# 3. 启动 Gateway（从项目根目录）
cd ..
.\start-gateway.ps1

# 4. 等待 Gateway 启动（看到 "Started GatewayServiceApplication"）

# 5. 测试 Gateway（从项目根目录，在另一个终端）
.\test-gateway.ps1

# 6. （可选）启动 auth-service
cd backend
mvn -pl auth-service spring-boot:run
```

---

## 🔗 相关文档

- [backend/README_SCRIPTS.md](./backend/README_SCRIPTS.md) - 脚本详细说明
- [backend/QUICK_START.md](./backend/QUICK_START.md) - backend 目录启动指南
- [backend/START_GATEWAY.md](./backend/START_GATEWAY.md) - Gateway 详细说明
