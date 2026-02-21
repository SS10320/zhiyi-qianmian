# 重新编译和启动 auth-service

## 问题原因
数据库唯一约束冲突（用户名或手机号重复）没有被正确处理，导致返回 500 错误。

## 已修复
1. ✅ 捕获 `DataIntegrityViolationException`（数据库约束异常）
2. ✅ 检查冲突字段（phone、username、email）
3. ✅ 转换为 `BusinessException`，返回 409 状态码

## 操作步骤

### 1. 停止当前运行的 auth-service
在运行 auth-service 的终端窗口按 `Ctrl+C`

### 2. 重新编译
```powershell
# 切换到 backend 目录
cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\backend"

# 重新编译
mvn clean compile -pl auth-service -DskipTests
```

### 3. 重新启动
```powershell
mvn -pl auth-service spring-boot:run
```

### 4. 测试注册
在浏览器中访问：`http://localhost:3000/register`

**测试场景：**
- ✅ 使用**新的手机号和用户名** → 应该注册成功
- ✅ 使用**已注册的手机号** → 应该显示 "手机号已被注册"（409 错误）
- ✅ 使用**已注册的用户名** → 应该显示 "用户名已被使用"（409 错误）

## 预期结果
- 业务错误（手机号/用户名重复）→ 返回 409，前端显示具体错误消息
- 系统错误 → 返回 500
- 注册成功 → 返回 200，自动跳转到登录页面
