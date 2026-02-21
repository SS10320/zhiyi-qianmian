# Gateway 服务启动指南

## Gateway 配置信息

- **端口**: 8080
- **服务名称**: gateway-service
- **需要 Nacos**: localhost:8848（服务发现）

## 路由配置

Gateway 会将以下路径路由到对应的服务：

1. **认证服务**:
   - 路径: `/api/auth/**`
   - 目标: `auth-service` (端口 8081)

2. **翻译服务**:
   - 路径: `/api/translation/**`
   - 目标: `translation-service` (端口 8082)

3. **品牌服务**:
   - 路径: `/api/brand/**`
   - 目标: `brand-service`

4. **数据服务**:
   - 路径: `/api/data/**`, `/data/**`
   - 目标: `data-service`

## 启动方式

### 方式 1: 使用脚本（推荐）

```powershell
.\start-gateway-simple.ps1
```

### 方式 2: 手动启动

```powershell
cd backend
mvn -pl gateway spring-boot:run
```

## 注意事项

### 1. Nacos 服务发现

Gateway 使用 Nacos 进行服务发现。如果 Nacos 未运行，Gateway 可能无法正常工作。

**检查 Nacos 是否运行**:
```powershell
netstat -ano | findstr ":8848" | findstr "LISTENING"
```

**如果 Nacos 未运行**:
- Gateway 可能无法找到 `auth-service` 和 `translation-service`
- 路由请求可能失败

### 2. Redis 配置（可选）

Gateway 配置了 Redis（用于限流），但如果没有 Redis，Gateway 仍然可以启动，只是限流功能不可用。

### 3. 服务注册

确保以下服务已启动并注册到 Nacos：
- ✅ auth-service (8081)
- ✅ translation-service (8082)

## 验证 Gateway 是否启动成功

### 1. 检查端口

```powershell
netstat -ano | findstr ":8080" | findstr "LISTENING"
```

如果看到输出，说明 Gateway 正在监听 8080 端口。

### 2. 检查启动日志

查看 Gateway 启动日志，应该看到：
- `Started GatewayApplication` 或类似消息
- 没有严重的错误信息

### 3. 测试路由

```powershell
# 测试健康检查
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/health"
```

## 前端配置

如果 Gateway 启动成功，可以修改前端配置使用 Gateway：

**frontend/vite.config.ts**:
```typescript
proxy: {
  '/api': {
    target: 'http://localhost:8080', // Gateway
    changeOrigin: true,
  },
}
```

## 故障排查

### Gateway 启动失败

1. **检查端口是否被占用**:
   ```powershell
   netstat -ano | findstr ":8080"
   ```

2. **检查 Nacos 是否运行**:
   ```powershell
   netstat -ano | findstr ":8848"
   ```

3. **查看启动日志**:
   - 查找 `ERROR` 或 `Exception` 关键字
   - 检查是否有服务发现相关的错误

### Gateway 无法路由请求

1. **检查目标服务是否运行**:
   - auth-service (8081)
   - translation-service (8082)

2. **检查服务是否注册到 Nacos**:
   - 访问 Nacos 控制台: http://localhost:8848/nacos
   - 查看服务列表

3. **检查 Gateway 日志**:
   - 查看是否有路由失败的错误信息

## 当前服务状态

- ✅ auth-service: 8081 (运行中)
- ✅ translation-service: 8082 (运行中)
- ⏳ gateway: 8080 (正在启动...)
- ✅ frontend: 3000 (运行中)
