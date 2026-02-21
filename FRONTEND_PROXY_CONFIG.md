# 前端 Proxy 配置说明

## ✅ 配置已完成

前端 Vite proxy 已配置为直接指向 **auth-service (8081)**，不再依赖 Gateway。

## 当前配置

**frontend/vite.config.ts**:
```typescript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8081', // 直接指向 auth-service
      changeOrigin: true,
    },
  },
}
```

## 请求流程

```
浏览器 → http://localhost:3000/api/auth/register
  ↓ (Vite proxy)
http://localhost:8081/api/auth/register (auth-service)
```

**优点**:
- ✅ 不需要 Gateway
- ✅ 不需要 Nacos 服务发现
- ✅ 简单直接，减少依赖

**缺点**:
- ⚠️ 不符合微服务架构（绕过了 Gateway）
- ⚠️ 如果以后需要 Gateway 的功能（限流、统一认证等），需要改回来

## ⚠️ 重要：需要重启前端服务

配置已修改，但需要**重启前端服务**才能生效。

### 操作步骤

1. **停止当前前端服务**:
   - 在运行前端的终端窗口按 `Ctrl+C`

2. **重新启动前端**:
   ```powershell
   cd frontend
   npm run dev
   ```

3. **验证配置**:
   - 访问 `http://localhost:3000/register`
   - 测试注册功能
   - 应该能正常工作了

## 当前服务状态

- ✅ auth-service: 8081 (运行中)
- ✅ translation-service: 8082 (运行中)
- ❌ gateway: 8080 (不需要)
- ✅ frontend: 3000 (需要重启以应用新配置)

## 测试注册功能

重启前端后，访问 `http://localhost:3000/register`，使用新的手机号测试注册。

预期结果：
- ✅ 注册成功 → 自动跳转到登录页面
- ✅ 手机号重复 → 显示 "手机号已被注册" (409 错误)
- ✅ 其他业务错误 → 显示相应的错误消息 (400/409)

## 如果还有问题

如果重启前端后仍然有问题，请检查：

1. **前端服务是否正常启动**:
   ```powershell
   netstat -ano | findstr ":3000" | findstr "LISTENING"
   ```

2. **auth-service 是否运行**:
   ```powershell
   netstat -ano | findstr ":8081" | findstr "LISTENING"
   ```

3. **浏览器控制台错误**:
   - 按 F12 打开开发者工具
   - 查看 Console 和 Network 标签页
   - 检查是否有错误信息
