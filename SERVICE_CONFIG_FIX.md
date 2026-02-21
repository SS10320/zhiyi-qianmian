# 服务配置问题修复

## 问题诊断

### 你的两个问题：

1. **后端端口是不是 8082？**
   - ❌ 不是
   - ✅ auth-service: **8081**
   - ✅ translation-service: **8082**
   - ❌ gateway: **8080** (未运行)

2. **Vite proxy target 是不是 8080/别的？**
   - ✅ 是的，当前是 **8080** (gateway)
   - ❌ 但 gateway **没有运行**，导致请求失败

## 问题原因

前端请求流程：
```
浏览器 → http://localhost:3000/api/auth/register
  ↓ (Vite proxy)
http://localhost:8080/api/auth/register (gateway)
  ↓ (gateway 路由)
http://localhost:8081/api/auth/register (auth-service)
```

**问题：** gateway (8080) 没有运行，所以第一步就失败了，返回 500 错误。

## 解决方案

### 方案 1：修改 Vite proxy 直接指向 auth-service（已修复）✅

我已经修改了 `frontend/vite.config.ts`，将 proxy target 从 `8080` 改为 `8081`。

**优点：**
- 不需要启动 gateway
- 不需要 Nacos 服务发现
- 简单直接

**缺点：**
- 不符合微服务架构（绕过了 gateway）
- 如果以后需要 gateway 的功能（限流、认证等），需要改回来

### 方案 2：启动 Gateway（可选）

如果需要使用 gateway，可以运行：
```powershell
cd backend
mvn -pl gateway spring-boot:run
```

**注意：** Gateway 需要 Nacos 服务发现，如果 Nacos 未运行，Gateway 可能无法正常工作。

## 下一步操作

1. **重启前端服务**（让 Vite proxy 配置生效）：
   ```powershell
   # 停止当前前端服务 (Ctrl+C)
   # 重新启动
   cd frontend
   npm run dev
   ```

2. **测试注册功能**：
   - 访问 `http://localhost:3000/register`
   - 使用新的手机号测试注册
   - 应该能正常工作了

## 当前服务状态

- ✅ auth-service: 8081 (运行中)
- ✅ translation-service: 8082 (运行中)
- ❌ gateway: 8080 (未运行，已改为直接访问 auth-service)
- ✅ frontend: 3000 (运行中)
