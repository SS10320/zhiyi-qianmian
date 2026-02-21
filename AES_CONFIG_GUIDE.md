# AES 密钥配置指南

## 已配置完成

AES-256 密钥已设置为用户级别的环境变量，名称为：`APP_AES256_KEY_B64`

## 配置详情

- **环境变量名称**: `APP_AES256_KEY_B64`
- **级别**: 用户级别（永久有效）
- **格式**: Base64 编码的 32 字节密钥

## 需要 AES 密钥的服务

1. **translation-service** (端口 8082)
   - 用于加密敏感数据字段

2. **auth-service** (端口 8081)
   - 如果使用加密字段功能

## 重启服务以应用配置

如果服务正在运行，需要重启才能读取新的环境变量：

### 重启 translation-service

```powershell
# 1. 停止当前服务（在运行它的终端窗口按 Ctrl+C）

# 2. 重新启动
cd backend
mvn -pl translation-service spring-boot:run
```

### 重启 auth-service

```powershell
# 1. 停止当前服务（在运行它的终端窗口按 Ctrl+C）

# 2. 重新启动
cd backend
mvn -pl auth-service spring-boot:run
```

## 验证配置

服务启动后，检查日志中是否有以下信息：

- ✅ **成功**: 服务正常启动，没有 "Missing AES key" 错误
- ❌ **失败**: 如果看到 "APP_AES256_KEY_B64 未配置，使用开发环境默认 AES 密钥" 警告，说明环境变量未正确读取

## 查看当前密钥

```powershell
# 查看用户级别的环境变量
[System.Environment]::GetEnvironmentVariable("APP_AES256_KEY_B64", "User")

# 查看当前进程的环境变量
$env:APP_AES256_KEY_B64
```

## 注意事项

1. **密钥安全**: 
   - 生产环境请使用安全的密钥管理方式
   - 不要将密钥提交到代码仓库

2. **密钥更换**:
   - 如果更换密钥，需要同步迁移已有加密数据
   - 否则已加密的数据将无法解密

3. **环境变量作用域**:
   - 用户级别：当前用户的所有新进程都可以访问
   - 系统级别：所有用户都可以访问（需要管理员权限）

## 故障排查

如果服务仍然报错 "Missing AES key"：

1. **检查环境变量是否设置**:
   ```powershell
   [System.Environment]::GetEnvironmentVariable("APP_AES256_KEY_B64", "User")
   ```

2. **确保服务在设置环境变量后启动**:
   - 环境变量在服务启动时读取
   - 如果服务在设置环境变量之前启动，需要重启服务

3. **检查服务启动日志**:
   - 查看是否有 "APP_AES256_KEY_B64 未配置" 的警告
   - 如果有，说明环境变量未正确读取
