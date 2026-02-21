# 环境变量配置指南

## 问题：为什么设置了系统环境变量，Node.js 还是读取不到？

**原因**：PowerShell 窗口在打开时会加载环境变量，但如果环境变量是在窗口打开**之后**设置的，需要**关闭并重新打开 PowerShell 窗口**才能生效。

## 解决方案

### 方法 1：使用修复后的启动脚本（推荐）

新的 `start.ps1` 脚本会自动从系统/用户环境变量中读取并设置到当前进程，**无需重启 PowerShell**。

直接运行：
```powershell
.\start.ps1
```

### 方法 2：手动设置并重启 PowerShell

1. **设置系统环境变量**：
   - 右键"此电脑" -> "属性" -> "高级系统设置" -> "环境变量"
   - 在"系统变量"或"用户变量"中添加：
     - 变量名：`DEEPSEEK_API_KEY`
     - 变量值：你的 DeepSeek API 密钥

2. **关闭所有 PowerShell 窗口**

3. **重新打开 PowerShell**，然后运行：
   ```powershell
   cd "D:\智译项目包\技术栈配置与环境搭建 - Technology Stack Configuration & Environment Setup\transcreation-mvp"
   npm run dev
   ```

### 方法 3：在当前 PowerShell 会话中临时设置

```powershell
$env:DEEPSEEK_API_KEY = "你的DeepSeek密钥"
$env:TRANSLATION_SERVICE_URL = "http://localhost:8082"
npm run dev
```

**注意**：这种方法只在当前 PowerShell 窗口有效，关闭窗口后失效。

## 验证环境变量

运行检查脚本：
```powershell
.\check-env.ps1
```

或者手动检查：
```powershell
# 检查系统环境变量
[System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'Machine')

# 检查用户环境变量
[System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'User')

# 检查当前进程环境变量
$env:DEEPSEEK_API_KEY
```

## 常见问题

### Q: 为什么启动脚本还是显示"未设置"？

A: 可能的原因：
1. 环境变量名称拼写错误（应该是 `DEEPSEEK_API_KEY`，注意大小写）
2. 环境变量设置在了错误的范围（应该设置"系统变量"或"用户变量"）
3. 需要以管理员权限设置系统环境变量

### Q: 如何确认环境变量已正确设置？

A: 运行 `.\check-env.ps1`，它会显示系统、用户、进程三个级别的环境变量状态。
