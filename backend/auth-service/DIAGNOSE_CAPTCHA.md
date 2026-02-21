# 验证码问题诊断指南

## 问题现象
验证码接口返回 500 Internal Server Error

## 诊断步骤

### 1. 检查服务是否运行

```powershell
# 检查 Gateway
Invoke-WebRequest -Uri "http://localhost:8080/gateway/health" -Method GET

# 检查 Auth Service
Invoke-WebRequest -Uri "http://localhost:8081/api/auth/health" -Method GET
```

### 2. 直接测试 Auth Service 验证码接口（绕过网关）

```powershell
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\backend\auth-service"
.\test-captcha-direct.ps1
```

### 3. 查看 Auth Service 日志

查看 auth-service 的控制台输出，查找以下错误：
- `验证码服务初始化失败`
- `创建Kaptcha实例失败`
- `生成图形验证码异常`

### 4. 常见问题及解决方案

#### 问题1: kaptcha 库初始化失败
**原因**: Java AWT 图形环境问题或字体加载失败

**解决方案**:
1. 确保在图形环境中运行（不是无头模式）
2. 检查系统字体是否可用
3. 如果问题持续，考虑使用简化的验证码实现

#### 问题2: 服务未正确编译
**解决方案**:
```powershell
cd backend\auth-service
mvn clean package -DskipTests
```

#### 问题3: 依赖缺失
**解决方案**:
```powershell
cd backend\auth-service
mvn dependency:resolve
```

### 5. 临时解决方案

如果 kaptcha 库持续有问题，可以：
1. 暂时禁用验证码（仅用于开发环境）
2. 使用简化的文本验证码
3. 使用第三方验证码服务

## 日志位置

- 控制台输出：查看启动 auth-service 的终端窗口
- 日志文件：检查 `logs/` 目录（如果配置了日志文件）
