# DeepSeek API 接入说明

## ✅ 已完成的工作

### 1. 创建 DeepSeek 客户端
- ✅ **DeepSeekClient.java** - 直接调用 DeepSeek API 的 Java 客户端
- ✅ **RestTemplateConfig.java** - HTTP 客户端配置
- ✅ **AiServiceClient.java** - 修改为使用 DeepSeek 客户端

### 2. 配置更新
- ✅ **application.yml** - 添加 DeepSeek API 配置项

## 🔧 配置步骤

### 1. 获取 DeepSeek API Key

1. 访问 [DeepSeek 官网](https://platform.deepseek.com/)
2. 注册/登录账户
3. 访问 [API Keys 页面](https://platform.deepseek.com/api_keys)
4. 创建新的 API 密钥（以 `sk-` 开头）
5. 复制 API 密钥

### 2. 配置 API Key

#### 方法1：环境变量（推荐）

在启动服务前设置环境变量：

**Windows (PowerShell):**
```powershell
$env:DEEPSEEK_API_KEY="sk-your-api-key-here"
```

**Windows (CMD):**
```cmd
set DEEPSEEK_API_KEY=sk-your-api-key-here
```

**Linux/Mac:**
```bash
export DEEPSEEK_API_KEY=sk-your-api-key-here
```

#### 方法2：配置文件

编辑 `backend/translation-service/src/main/resources/application.yml`：

```yaml
deepseek:
  api-key: sk-your-api-key-here  # 直接在这里设置（不推荐，安全性较低）
  model: deepseek-chat
  temperature: 0.7
  max-tokens: 2000
```

⚠️ **注意**：不要将包含真实 API Key 的配置文件提交到代码仓库！

### 3. 配置说明

| 配置项 | 说明 | 默认值 | 可选值 |
|--------|------|--------|--------|
| `deepseek.api-key` | DeepSeek API 密钥 | 空 | 必填 |
| `deepseek.model` | 使用的模型 | `deepseek-chat` | `deepseek-chat`, `deepseek-coder` |
| `deepseek.temperature` | 温度参数（控制随机性） | `0.7` | 0.0-1.0 |
| `deepseek.max-tokens` | 最大生成 token 数 | `2000` | 1-4096 |

## 🚀 使用方式

### 转译接口

转译引擎会自动使用 DeepSeek API 进行转译，无需额外配置。

**接口地址：** `POST /translation/translate`

**请求示例：**
```json
{
  "sourceText": "这是一款高品质的产品",
  "sourceLang": "zh",
  "targetLang": "en",
  "brandId": 1,
  "category": "electronics",
  "targetMarket": "US",
  "brandStyle": "value-oriented"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "sourceText": "这是一款高品质的产品",
    "translatedText": "This is a high-quality product",
    "sourceLang": "zh",
    "targetLang": "en",
    "status": 1,
    "translateTime": "2026-02-08T10:00:00",
    "duration": 1500
  }
}
```

## 🔍 故障排查

### 1. API Key 未配置

**错误信息：**
```
DeepSeek API Key 未配置，请在 application.yml 中配置 deepseek.api-key
```

**解决方案：**
- 检查环境变量 `DEEPSEEK_API_KEY` 是否设置
- 检查 `application.yml` 中 `deepseek.api-key` 是否配置

### 2. API Key 无效

**错误信息：**
```
转译失败: 401 Unauthorized
```

**解决方案：**
- 检查 API Key 是否正确（以 `sk-` 开头）
- 确认 API Key 是否已激活
- 检查账户是否有余额

### 3. 配额不足

**错误信息：**
```
转译失败: 429 Too Many Requests
```

**解决方案：**
- 访问 [DeepSeek 余额页面](https://platform.deepseek.com/balance) 充值
- 检查使用量限制
- 稍后重试

### 4. 网络连接问题

**错误信息：**
```
转译失败: Connection timeout
```

**解决方案：**
- 检查网络连接
- 确认可以访问 `https://api.deepseek.com`
- 检查防火墙设置

## 📊 性能优化

### 1. 调整温度参数

- **较低温度 (0.3-0.5)**：输出更确定、更一致，适合专业术语转译
- **中等温度 (0.7)**：平衡创造性和准确性，适合通用转译
- **较高温度 (0.9-1.0)**：输出更随机、更有创造性，适合创意文案

### 2. 调整最大 Token 数

- **短文本 (500-1000)**：产品标题、简短描述
- **中等文本 (1000-2000)**：产品详情、中等长度文案
- **长文本 (2000-4000)**：长文章、详细说明

### 3. 模型选择

- **deepseek-chat**：通用对话和转译，适合大多数场景
- **deepseek-coder**：编程相关内容，适合技术文档转译

## 🔒 安全建议

1. **不要提交 API Key 到代码仓库**
   - 使用环境变量或配置中心（如 Nacos）
   - 使用 `.gitignore` 排除包含敏感信息的配置文件

2. **定期轮换 API Key**
   - 定期更新 API Key
   - 删除不再使用的 API Key

3. **监控使用量**
   - 定期检查 API 使用量和费用
   - 设置使用量告警

4. **限制访问**
   - 在生产环境中限制 API 访问
   - 使用 IP 白名单（如果 DeepSeek 支持）

## ✅ 测试

### 测试转译功能

```powershell
# 设置 API Key
$env:DEEPSEEK_API_KEY="sk-your-api-key-here"

# 启动服务
cd backend
mvn -pl translation-service spring-boot:run

# 测试转译（另一个终端）
$body = @{
    sourceText = "这是一款高品质的产品"
    sourceLang = "zh"
    targetLang = "en"
    brandId = 1
    category = "electronics"
    targetMarket = "US"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8082/translation/translate" `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

## 📝 总结

✅ **DeepSeek API 已成功接入转译引擎！**

- ✅ 直接调用 DeepSeek API，无需外部服务
- ✅ 支持配置化，灵活调整参数
- ✅ 完善的错误处理
- ✅ 安全的环境变量配置

**下一步：**
1. 配置 DeepSeek API Key
2. 启动 translation-service
3. 测试转译功能
