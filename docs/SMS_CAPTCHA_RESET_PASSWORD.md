# 图形验证码与密码修改功能实现文档（无短信）

## ✅ 已完成功能

### 1. 图形验证码防刷

#### 1.1 依赖配置
- ✅ 添加Kaptcha图形验证码生成库

#### 1.2 验证码服务
- ✅ `CaptchaService`: 图形验证码服务
  - 生成4位字符验证码（数字+字母）
  - 生成Base64图片
  - Redis存储验证码（5分钟过期）
  - 一次性验证（验证后删除）

#### 1.3 API接口
- ✅ `GET /api/auth/captcha`: 生成图形验证码
  - 返回: `{ captchaId, imageBase64 }`

### 2. 密码修改功能（无短信）

#### 2.1 后端实现
- ✅ `ResetPasswordRequest`: 密码修改请求DTO（含 `oldPassword` + 图形验证码字段）
- ✅ `AuthService.resetPassword()`: 修改密码服务方法（校验旧密码 + 图形验证码）
- ✅ `AuthController.resetPassword()`: 修改密码API

#### 2.2 前端实现
- ✅ `ResetPassword.vue`: 修改密码页面
  - 手机号输入
  - 图形验证码验证
  - 旧密码输入
  - 新密码设置
  - 确认密码验证

### 3. 前端页面更新

#### 3.1 登录页面 (`Login.vue`)
- ✅ 移除短信验证码登录
- ✅ 保留手机号+密码登录
- ✅ 添加“修改密码”入口

#### 3.2 注册页面 (`Register.vue`)
- ✅ 注册改为：手机号 + 密码 + 图形验证码（无短信）

#### 3.3 路由配置
- ✅ 添加 `/reset-password` 路由（用于修改密码页）

## 📋 API接口文档

### 1. 生成图形验证码
```
GET /api/auth/captcha

响应:
{
  "code": 200,
  "message": "success",
  "data": {
    "captchaId": "uuid-string",
    "imageBase64": "data:image/png;base64,..."
  }
}
```

### 2. 修改密码
```
POST /api/auth/reset-password
Content-Type: application/json

请求体:
{
  "phone": "13800138000",
  "oldPassword": "oldpass123",
  "newPassword": "newpass123",
  "captchaId": "uuid-string",
  "captchaCode": "A1B2"
}

响应:
{
  "code": 200,
  "message": "密码修改成功，请使用新密码登录"
}
```

## 🔧 配置说明

### 1. 阿里云短信服务配置

在 `application.yml` 中配置（或使用环境变量）：

```yaml
aliyun:
  sms:
    access-key-id: ${ALIYUN_SMS_ACCESS_KEY_ID:}
    access-key-secret: ${ALIYUN_SMS_ACCESS_KEY_SECRET:}
    sign-name: ${ALIYUN_SMS_SIGN_NAME:智译千面}
    register-template-code: ${ALIYUN_SMS_REGISTER_TEMPLATE_CODE:SMS_123456789}
    login-template-code: ${ALIYUN_SMS_LOGIN_TEMPLATE_CODE:SMS_123456789}
    reset-password-template-code: ${ALIYUN_SMS_RESET_PASSWORD_TEMPLATE_CODE:SMS_123456789}
    enabled: ${ALIYUN_SMS_ENABLED:false}  # 默认关闭
```

**环境变量配置**：
- `ALIYUN_SMS_ACCESS_KEY_ID`: 阿里云AccessKey ID
- `ALIYUN_SMS_ACCESS_KEY_SECRET`: 阿里云AccessKey Secret
- `ALIYUN_SMS_SIGN_NAME`: 短信签名（需在阿里云控制台申请）
- `ALIYUN_SMS_REGISTER_TEMPLATE_CODE`: 注册验证码模板代码
- `ALIYUN_SMS_LOGIN_TEMPLATE_CODE`: 登录验证码模板代码
- `ALIYUN_SMS_RESET_PASSWORD_TEMPLATE_CODE`: 密码重置验证码模板代码
- `ALIYUN_SMS_ENABLED`: 是否启用真实短信发送（true/false）

### 2. 图形验证码配置

```yaml
captcha:
  width: 120
  height: 40
  length: 4
  expire-seconds: 300  # 5分钟过期
```

### 3. Redis配置

确保Redis已启动，图形验证码存储在Redis中。

## 🚀 使用说明

### 1. 配置阿里云短信服务（生产环境）

1. **申请阿里云账号**：访问 https://www.aliyun.com/
2. **开通短信服务**：在阿里云控制台开通短信服务
3. **创建AccessKey**：在RAM访问控制中创建AccessKey
4. **申请短信签名**：在短信服务控制台申请签名（如"智译千面"）
5. **创建短信模板**：创建注册、登录、密码重置三个模板
   - 模板内容示例：`您的验证码是${code}，5分钟内有效。`
6. **配置环境变量**：设置上述环境变量
7. **启用短信服务**：设置 `ALIYUN_SMS_ENABLED=true`

### 2. 开发环境测试

开发环境默认使用模拟模式（`ALIYUN_SMS_ENABLED=false`）：
- 不会真实发送短信
- API响应中会返回验证码（便于测试）
- 日志中记录发送信息

### 3. 测试流程

#### 注册流程（带图形验证码）：
1. 访问注册页面
2. 自动加载图形验证码
3. 输入手机号和图形验证码
4. 点击"获取验证码"（需要先验证图形验证码）
5. 输入短信验证码
6. 设置密码并完成注册

#### 登录流程（验证码登录带图形验证码）：
1. 访问登录页面，选择"验证码登录"
2. 自动加载图形验证码
3. 输入手机号和图形验证码
4. 点击"获取验证码"（需要先验证图形验证码）
5. 输入短信验证码
6. 完成登录

#### 密码重置流程：
1. 访问密码重置页面（或从登录页点击"忘记密码"）
2. 自动加载图形验证码
3. 输入手机号和图形验证码
4. 点击"获取验证码"（需要先验证图形验证码）
5. 输入短信验证码
6. 设置新密码
7. 完成重置，跳转登录页

## ⚠️ 注意事项

1. **图形验证码**：
   - 验证码存储在Redis中，5分钟过期
   - 验证成功后自动删除（一次性使用）
   - 验证失败后需要刷新验证码

2. **短信验证码**：
   - 验证码存储在数据库中，5分钟过期
   - 验证成功后标记为已使用
   - 同一手机号同一类型每分钟最多发送1次（建议添加限流）

3. **安全建议**：
   - 生产环境必须启用真实短信服务
   - 建议添加IP限流防止恶意刷验证码
   - 建议添加手机号限流（如每天最多发送10次）
   - 图形验证码建议增加难度（如添加干扰线、扭曲等）

4. **阿里云短信模板**：
   - 模板必须包含 `${code}` 变量
   - 模板需要审核通过后才能使用
   - 不同场景使用不同模板代码

## 📝 待优化项

1. **限流功能**：
   - IP限流（防止恶意刷验证码）
   - 手机号限流（防止频繁发送）
   - 图形验证码请求限流

2. **验证码优化**：
   - 图形验证码增加难度（干扰线、扭曲、噪点）
   - 支持滑动验证码
   - 支持行为验证码（如阿里云验证码）

3. **短信优化**：
   - 短信发送失败重试机制
   - 短信发送记录和统计
   - 支持多短信服务商切换

4. **安全增强**：
   - 密码强度验证
   - 密码历史记录（防止使用最近N次密码）
   - 异常登录检测

---

**完成时间**: 2024-12-19  
**状态**: ✅ 已完成
