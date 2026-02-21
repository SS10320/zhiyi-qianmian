# 如何获取 DeepSeek API Key

## 步骤 1：访问 DeepSeek 平台

1. 打开浏览器，访问：**https://platform.deepseek.com**
2. 如果没有账号，点击"注册"创建账号
3. 如果已有账号，直接登录

## 步骤 2：获取 API Key

1. 登录后，进入 **API Keys** 页面：
   - 直接访问：https://platform.deepseek.com/api_keys
   - 或在控制台中找到 "API Keys" / "API 密钥" 菜单

2. 点击 **"Create API Key"** / **"创建 API 密钥"**

3. 输入密钥名称（可选，如：`transcreation-mvp`）

4. 点击 **"Create"** / **"创建"**

5. **重要**：复制生成的 API Key（只显示一次，请妥善保存）
   - 格式类似：`sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`

## 步骤 3：设置到系统环境变量

### 方法 1：使用自动设置脚本（推荐）

```powershell
.\setup-deepseek-key.ps1
```

脚本会引导你输入 API Key 并自动设置。

### 方法 2：手动设置

#### Windows 图形界面：

1. 右键"此电脑" -> "属性"
2. 点击"高级系统设置"
3. 点击"环境变量"
4. 在"用户变量"（或"系统变量"）中点击"新建"
5. 变量名：`DEEPSEEK_API_KEY`
6. 变量值：粘贴你的 API Key
7. 点击"确定"保存

#### PowerShell 命令（用户变量，无需管理员）：

```powershell
[System.Environment]::SetEnvironmentVariable('DEEPSEEK_API_KEY', '你的API密钥', 'User')
```

#### PowerShell 命令（系统变量，需要管理员权限）：

```powershell
# 需要以管理员身份运行 PowerShell
[System.Environment]::SetEnvironmentVariable('DEEPSEEK_API_KEY', '你的API密钥', 'Machine')
```

## 步骤 4：验证设置

### 方法 1：使用检查脚本

```powershell
.\check-env.ps1
```

### 方法 2：手动检查

```powershell
# 检查用户变量
[System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'User')

# 检查系统变量
[System.Environment]::GetEnvironmentVariable('DEEPSEEK_API_KEY', 'Machine')

# 检查当前进程变量
$env:DEEPSEEK_API_KEY
```

## 步骤 5：重启服务

**重要**：设置环境变量后，需要：
1. 关闭当前的 PowerShell 窗口
2. 重新打开新的 PowerShell 窗口
3. 运行 `.\start.ps1` 或 `npm run dev`

或者使用修复后的 `start.ps1` 脚本，它会自动加载系统/用户环境变量，无需重启 PowerShell。

## 注意事项

1. **API Key 安全**：
   - 不要将 API Key 提交到 Git 仓库
   - 不要分享给他人
   - 如果泄露，立即在 DeepSeek 平台删除并重新生成

2. **API Key 用途**：
   - `DEEPSEEK_API_KEY` 主要用于**回退机制**
   - 系统优先使用 `translation-service`（Java 服务，已集成 DeepSeek）
   - 只有当 `translation-service` 失败时，才会使用 `DEEPSEEK_API_KEY` 直接调用 DeepSeek API

3. **费用**：
   - DeepSeek 提供免费额度，但超出后需要付费
   - 建议在 DeepSeek 平台查看使用情况和费用

## 常见问题

### Q: 我没有 DeepSeek 账号怎么办？

A: 访问 https://platform.deepseek.com 注册账号，通常只需要邮箱验证。

### Q: 设置后还是显示"未找到"？

A: 
1. 确认环境变量名称正确：`DEEPSEEK_API_KEY`（注意大小写）
2. 关闭并重新打开 PowerShell 窗口
3. 或使用 `.\start.ps1` 脚本（会自动加载）

### Q: 必须设置 DEEPSEEK_API_KEY 吗？

A: **不是必须的**。只要 `translation-service` 正常运行，系统就能正常工作。`DEEPSEEK_API_KEY` 只是一个回退选项，用于在 `translation-service` 失败时直接调用 DeepSeek API。

### Q: 如何查看 API Key 使用情况？

A: 登录 DeepSeek 平台，在控制台查看使用统计和账单。
