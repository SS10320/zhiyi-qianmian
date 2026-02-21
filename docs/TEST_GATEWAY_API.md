# API Gateway 转发功能测试指南

## 📋 前置条件

1. **基础设施服务已启动**
   ```bash
   cd docker
   docker compose ps
   ```
   确认 MySQL、Redis、Nacos 都在运行

2. **Gateway 服务已启动**
   ```bash
   cd backend
   mvn -pl gateway spring-boot:run
   ```
   - Gateway 运行在 `http://localhost:8080`
   - 确认 Gateway 已注册到 Nacos（访问 `http://localhost:8848/nacos` 查看）

3. **auth-service 服务已启动**（可选，用于完整测试）
   ```bash
   cd backend
   mvn -pl auth-service spring-boot:run
   ```
   - auth-service 运行在 `http://localhost:8081`
   - 确认 auth-service 已注册到 Nacos

---

## 🧪 测试方法

### 方法 1：使用测试脚本（推荐）

#### PowerShell 脚本
```powershell
.\test-gateway-api.ps1
```

#### CMD 脚本
```cmd
test-gateway-api.cmd
```

### 方法 2：手动测试（使用 curl 或浏览器）

#### 测试 1：健康检查端点
```bash
# 通过 Gateway 访问 auth-service 健康检查
curl http://localhost:8080/api/auth/health

# 预期响应（如果 auth-service 已启动）：
# {"code":200,"message":"success","data":"auth-service is running"}
```

#### 测试 2：验证码接口
```bash
# 通过 Gateway 访问验证码接口
curl http://localhost:8080/api/auth/captcha

# 预期响应（如果 auth-service 已启动）：
# {"code":200,"message":"success","data":{"captchaId":"xxx","imageBase64":"xxx"}}
```

#### 测试 3：直接访问 auth-service（对比测试）
```bash
# 直接访问 auth-service（不经过 Gateway）
curl http://localhost:8081/api/auth/health

# 预期响应：
# {"code":200,"message":"success","data":"auth-service is running"}
```

### 方法 3：使用浏览器测试

1. **健康检查**
   - 访问：`http://localhost:8080/api/auth/health`
   - 预期：看到 JSON 响应 `{"code":200,"message":"success","data":"auth-service is running"}`

2. **验证码接口**
   - 访问：`http://localhost:8080/api/auth/captcha`
   - 预期：看到 JSON 响应，包含 `captchaId` 和 `imageBase64`

3. **根路径（无路由）**
   - 访问：`http://localhost:8080`
   - 预期：404 Whitelabel Error Page（正常，因为没有匹配的路由）

---

## 🔍 验证 Gateway 路由配置

### 检查 Nacos 服务注册

1. 访问 Nacos 控制台：`http://localhost:8848/nacos`
2. 登录：用户名 `nacos`，密码 `nacos`
3. 进入 **服务管理** → **服务列表**
4. 确认以下服务已注册：
   - `gateway-service`（必须）
   - `auth-service`（如果已启动）

### 检查 Gateway 路由日志

启动 Gateway 时，查看控制台日志，应该看到类似输出：
```
RouteDefinition: {id='auth-service', predicates=[{name='Path', args={pattern=/api/auth/**}}], ...}
```

---

## ⚠️ 常见问题

### 问题 1：503 Service Unavailable

**原因**：auth-service 未启动或未注册到 Nacos

**解决方案**：
1. 启动 auth-service：`cd backend && mvn -pl auth-service spring-boot:run`
2. 等待服务注册到 Nacos（约 10-30 秒）
3. 在 Nacos 控制台确认 `auth-service` 已注册
4. 重新测试

### 问题 2：404 Not Found

**原因**：路由配置不匹配

**解决方案**：
1. 检查 Gateway 配置：`backend/gateway/src/main/resources/application.yml`
2. 确认路由配置：
   ```yaml
   routes:
     - id: auth-service
       uri: lb://auth-service
       predicates:
         - Path=/api/auth/**
   ```
3. 确认 auth-service 的 Controller 路径：`@RequestMapping("/api/auth")`
4. 重启 Gateway 服务

### 问题 3：Connection refused

**原因**：Gateway 未启动

**解决方案**：
1. 启动 Gateway：`cd backend && mvn -pl gateway spring-boot:run`
2. 等待 Gateway 完全启动（看到 "Started GatewayServiceApplication"）
3. 重新测试

### 问题 4：CORS 错误（浏览器测试时）

**原因**：CORS 配置未生效

**解决方案**：
1. 检查 Gateway 配置中的 `globalcors` 配置
2. 确认已配置 `allowedOrigins: "*"`
3. 重启 Gateway 服务

---

## 📊 测试结果说明

### ✅ 成功标志

- **200 OK**：请求成功，Gateway 正确转发到 auth-service
- **响应内容正确**：返回的 JSON 数据符合预期

### ⚠️ 警告标志

- **503 Service Unavailable**：Gateway 配置正常，但目标服务不可用
  - 说明：路由配置正确，但 auth-service 未启动或未注册

### ❌ 失败标志

- **404 Not Found**：路由未匹配
  - 说明：Gateway 路由配置可能有问题
- **Connection refused**：Gateway 未启动
- **500 Internal Server Error**：服务内部错误（查看日志）

---

## 🎯 完整测试流程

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
   等待看到：`Started GatewayServiceApplication`

3. **验证 Nacos 注册**
   - 访问 `http://localhost:8848/nacos`
   - 确认 `gateway-service` 已注册

4. **启动 auth-service**（可选）
   ```bash
   cd backend
   mvn -pl auth-service spring-boot:run
   ```
   等待看到：`Started AuthServiceApplication`

5. **运行测试脚本**
   ```bash
   .\test-gateway-api.ps1
   ```

6. **验证结果**
   - 如果看到 200 响应，说明转发成功 ✅
   - 如果看到 503，说明路由配置正确，但服务未启动 ⚠️
   - 如果看到 404，说明路由配置有问题 ❌

---

## 📝 测试用例清单

- [ ] Gateway 根路径返回 404（正常）
- [ ] Gateway 转发 `/api/auth/health` 到 auth-service
- [ ] Gateway 转发 `/api/auth/captcha` 到 auth-service
- [ ] Nacos 控制台显示 gateway-service 已注册
- [ ] Nacos 控制台显示 auth-service 已注册（如果已启动）
- [ ] CORS 配置生效（浏览器测试无跨域错误）

---

## 🔗 相关文档

- [Gateway 路由配置](../backend/gateway/src/main/resources/application.yml)
- [auth-service API 文档](../backend/auth-service/src/main/java/com/zhiyiqianmian/auth/controller/AuthController.java)
