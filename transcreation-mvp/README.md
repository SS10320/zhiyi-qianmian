# Transcreation MVP - Orchestrator 服务

## 环境变量配置

### 必需的环境变量

1. **DEEPSEEK_API_KEY**（可选，但建议配置）
   - 用于直接调用 DeepSeek API 的回退路径
   - 如果未配置，系统会优先使用 `translation-service`，失败后回退到本地 mock

2. **TRANSLATION_SERVICE_URL**（可选）
   - Java translation-service 的地址
   - 默认值：`http://localhost:8082`

### 如何配置环境变量

#### 方法 1：系统环境变量（推荐，永久生效）

1. 打开 Windows 系统环境变量设置：
   - 右键"此电脑" -> "属性" -> "高级系统设置" -> "环境变量"
   - 在"系统变量"中添加：
     - 变量名：`DEEPSEEK_API_KEY`
     - 变量值：你的 DeepSeek API 密钥

2. 重启 PowerShell 窗口，环境变量会自动加载

#### 方法 2：PowerShell 会话变量（临时，仅当前窗口有效）

```powershell
$env:DEEPSEEK_API_KEY = "你的DeepSeek密钥"
$env:TRANSLATION_SERVICE_URL = "http://localhost:8082"
```

#### 方法 3：使用 .env 文件（开发环境）

1. 复制 `.env.example` 为 `.env`
2. 在 `.env` 文件中填入你的配置
3. 注意：`.env` 文件中的配置不会覆盖系统环境变量

## 启动服务

### 方式 1：使用启动脚本（推荐）

```powershell
.\start.ps1
```

启动脚本会自动：
- 检查 Node.js 是否安装
- 检查并安装依赖
- 显示环境变量状态
- 启动服务

### 方式 2：使用 npm 命令

```powershell
npm run dev
```

## 验证环境变量

启动后，查看控制台输出：
- 如果看到 `[env] DEEPSEEK_API_KEY 已加载`，说明环境变量配置成功
- 如果看到 `[env] DEEPSEEK_API_KEY 未找到`，说明需要配置环境变量

## 服务地址

- 服务地址：http://localhost:4000
- 健康检查：http://localhost:4000/health
- API 文档：http://localhost:4000/v1/transcreate

## 故障排查

### 问题：`[transcreation] 未配置 DEEPSEEK_API_KEY`

**原因**：Node.js 进程没有读取到系统环境变量

**解决方案**：
1. 确认已在系统环境变量中设置 `DEEPSEEK_API_KEY`
2. **关闭当前 PowerShell 窗口，重新打开一个新的 PowerShell 窗口**
3. 在新窗口中启动服务（系统环境变量需要新窗口才能生效）

### 问题：服务启动失败

1. 检查端口 4000 是否被占用：
   ```powershell
   netstat -ano | findstr :4000
   ```
2. 如果被占用，终止进程或修改 `PORT` 环境变量
