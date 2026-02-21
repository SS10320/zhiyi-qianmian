# 下一步操作指南

## ✅ 已完成
1. ✅ 修复 Flyway 迁移失败问题（版本 5）
2. ✅ auth-service 已成功启动（端口 8081）
3. ✅ 移除验证码功能
4. ✅ 修复 UserMapper.existsByPhone 返回类型

## 🔍 当前状态
- **auth-service** (8081): ✅ 运行中
- **translation-service** (8082): ✅ 运行中  
- **frontend** (3000): ✅ 运行中
- **gateway** (8080): ❌ 未启动（可选，前端可以直接访问 auth-service）

## 📝 下一步操作

### 1. 测试注册功能

#### 方法 A：在浏览器中测试（推荐）
1. 打开浏览器访问：`http://localhost:3000/register`
2. 填写注册信息：
   - 手机号：任意11位手机号（如：13800001234）
   - 密码：至少6位（如：test123456）
   - 确认密码：与密码相同
   - 用户名：可选
   - 邮箱：可选
   - ✅ 勾选"我已阅读并同意用户协议和隐私政策"
3. 点击"立即注册"
4. **预期结果**：
   - 注册成功后显示"注册成功，请登录"
   - 自动跳转到登录页面 (`/login`)

#### 方法 B：使用 PowerShell 测试 API
```powershell
$body = '{"phone":"13800001234","password":"test123456","username":"testuser","email":"test@example.com","agreedTerms":true,"agreedPrivacy":true}'
Invoke-RestMethod -Uri 'http://localhost:8081/api/auth/register' -Method Post -Body $body -ContentType 'application/json'
```

### 2. 如果注册失败（500 错误）

#### 检查步骤：
1. **查看 auth-service 日志**：
   - 找到启动 auth-service 的终端窗口
   - 查看最新的错误日志
   - 常见错误：
     - 数据库连接失败
     - 表结构不匹配
     - 字段约束冲突（如 username 唯一约束）

2. **检查数据库表结构**：
   ```sql
   -- 连接数据库
   mysql -h localhost -P 3307 -u root -prt10320A@ zhiyi_qianmian
   
   -- 检查表结构
   DESCRIBE sys_user;
   
   -- 检查是否有数据
   SELECT * FROM sys_user LIMIT 5;
   ```

3. **重新编译 auth-service**（如果修改了代码）：
   ```powershell
   cd backend
   mvn clean compile -pl auth-service
   ```

### 3. 启动 Gateway（可选）

如果前端需要通过 Gateway 访问后端服务：

```powershell
cd backend
mvn -pl gateway spring-boot:run
```

**注意**：Gateway 需要 Nacos 服务发现，如果 Nacos 未启动，Gateway 可能无法正常工作。前端可以直接访问 `http://localhost:8081/api/auth/register`，所以 Gateway 不是必需的。

### 4. 验证注册跳转功能

注册成功后，检查：
- ✅ 是否显示成功消息
- ✅ 是否自动跳转到 `/login` 页面
- ✅ 登录页面是否正常显示

如果跳转失败，检查：
- 浏览器控制台是否有 JavaScript 错误
- Vue Router 配置是否正确
- 前端路由 `/login` 是否存在

## 🐛 常见问题

### Q: 注册返回 500 错误
**A**: 
1. 检查 auth-service 日志
2. 确认数据库连接正常
3. 确认 `sys_user` 表存在且结构正确
4. 检查是否有字段约束冲突（如 username 唯一约束）

### Q: 注册成功但未跳转
**A**:
1. 检查浏览器控制台是否有错误
2. 检查 `Register.vue` 中的 `router.push('/login')` 是否执行
3. 确认 `/login` 路由已配置

### Q: 手机号已存在错误
**A**: 这是正常的，说明该手机号已经注册过。请使用其他手机号测试。

## 📞 需要帮助？

如果遇到问题，请提供：
1. 错误信息（从 auth-service 日志或浏览器控制台）
2. 具体的操作步骤
3. 相关的截图（如果有）
