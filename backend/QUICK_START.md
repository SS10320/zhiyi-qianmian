# 🚀 快速启动指南

## 第一步：启动 Docker Desktop

1. 打开 **Docker Desktop** 应用
2. 等待 Docker Desktop 完全启动（系统托盘图标不再转动）
3. 验证 Docker 是否运行：
   ```bash
   docker info
   ```
   如果看到服务器信息（不是错误），说明 Docker 已启动

---

## 第二步：启动基础设施服务

在项目根目录运行：

```bash
cd docker
docker compose up -d
```

等待所有服务启动（约 30-60 秒），然后验证：

```bash
docker compose ps
```

应该看到以下服务都在运行：
- `mysql-server` - 状态：`Up`
- `redis-server` - 状态：`Up`
- `nacos-server` - 状态：`Up`

---

## 第三步：启动 Gateway 服务

在 `backend` 目录运行：

**方式 A：使用启动脚本**
```powershell
.\start-gateway.ps1
```

**方式 B：手动启动**
```bash
mvn -pl gateway spring-boot:run
```

等待看到以下日志表示启动成功：
```
Started GatewayServiceApplication in X.XXX seconds
```

---

## 第四步：验证 Gateway 已注册到 Nacos

1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 登录：用户名 `nacos`，密码 `nacos`
3. 进入 **服务管理** → **服务列表**
4. 确认 `gateway-service` 已注册

---

## 第五步：测试 Gateway 转发

在 `backend` 目录运行：

```powershell
.\test-gateway-simple.ps1
```

**预期结果：**
- 如果 auth-service 未启动：返回 503（正常，说明路由配置正确）
- 如果 auth-service 已启动：返回 200 和 JSON 响应

---

## 第六步（可选）：启动 auth-service

在另一个终端窗口：

```bash
cd backend
mvn -pl auth-service spring-boot:run
```

等待启动完成后，再次运行测试脚本，应该看到 200 响应。

---

## ⚠️ 常见问题

### 问题 1：Docker Desktop 无法启动

**解决方案：**
1. 检查 Docker Desktop 是否已安装
2. 重启 Docker Desktop
3. 检查 Windows 功能中是否启用了 WSL 2 或 Hyper-V

### 问题 2：`docker compose ps` 报错

**错误信息：** `error during connect: Get "http://%2F%2F.%2Fpipe%2FdockerDesktopLinuxEngine"`

**解决方案：**
1. 确保 Docker Desktop 已启动
2. 等待 Docker Desktop 完全启动（系统托盘图标稳定）
3. 重新运行 `docker compose ps`

### 问题 3：Gateway 无法连接到 Nacos

**解决方案：**
1. 检查 Nacos 是否运行：`docker compose ps`（在 `docker` 目录）
2. 访问 Nacos 控制台：`http://localhost:8848/nacos`
3. 如果无法访问，检查 Nacos 日志：`docker compose logs nacos`

### 问题 4：测试脚本返回 503

**原因：** auth-service 未启动或未注册到 Nacos

**解决方案：**
1. 启动 auth-service：`cd backend && mvn -pl auth-service spring-boot:run`
2. 等待服务注册（约 10-30 秒）
3. 在 Nacos 控制台确认 `auth-service` 已注册
4. 重新测试

---

## 📋 完整启动顺序检查清单

- [ ] Docker Desktop 已启动
- [ ] 基础设施服务已启动（MySQL、Redis、Nacos）
- [ ] Gateway 服务已启动
- [ ] Gateway 已注册到 Nacos
- [ ] 测试脚本可以访问 Gateway
- [ ] （可选）auth-service 已启动并注册

---

## 🔗 相关文档

- [Gateway 启动指南](./START_GATEWAY.md)
- [Gateway 测试指南](../docs/TEST_GATEWAY_API.md)
