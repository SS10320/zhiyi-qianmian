# DeepSeek V3.2 深度思考模式配置说明

## ✅ 已完成的配置

### 1. 模型配置
- ✅ **模型名称**: `deepseek-reasoner` (DeepSeek V3.2 深度思考模式)
- ✅ **最大 Token**: `4000` (深度思考模式需要更多 token)
- ✅ **深度思考强度**: `medium` (可配置为 low, medium, high)

### 2. 系统提示词优化
- ✅ 针对深度思考模式优化了系统提示词
- ✅ 引导模型进行深度语义分析
- ✅ 强调文化背景理解和本地化适配

## 🔧 配置步骤

### 1. 获取 DeepSeek API Key

1. 访问 [DeepSeek 官网](https://platform.deepseek.com/)
2. 注册/登录账户
3. 访问 [API Keys 页面](https://platform.deepseek.com/api_keys)
4. 创建新的 API 密钥（以 `sk-` 开头）
5. 复制 API 密钥

### 2. 配置 API Key

#### 方法1：环境变量（推荐）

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
  api-key: sk-your-api-key-here  # 请在此处填写您的 API Key
```

⚠️ **注意**：不要将包含真实 API Key 的配置文件提交到代码仓库！

### 3. 配置说明

| 配置项 | 说明 | 当前值 | 可选值 |
|--------|------|--------|--------|
| `deepseek.api-key` | DeepSeek API 密钥 | **请填写** | 必填 |
| `deepseek.model` | 使用的模型 | `deepseek-reasoner` | `deepseek-reasoner` (V3.2深度思考) |
| `deepseek.temperature` | 温度参数 | `0.7` | 0.0-1.0 |
| `deepseek.max-tokens` | 最大生成 token 数 | `4000` | 1-8192 |
| `deepseek.reasoning-effort` | 深度思考强度 | `medium` | `low`, `medium`, `high` |

### 4. 深度思考强度说明

- **low**: 轻度思考，响应速度快，适合简单转译
- **medium**: 中等思考，平衡速度和质量，**推荐用于转译**
- **high**: 深度思考，响应时间较长，适合复杂文化转译

## 🚀 使用方式

### 转译接口

转译引擎会自动使用 DeepSeek V3.2 深度思考模式进行转译。

**接口地址：** `POST /translation/translate`

**请求示例：**
```json
{
  "sourceText": "这是一款高品质的产品，采用先进技术制造，适合日常使用。",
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
    "sourceText": "这是一款高品质的产品，采用先进技术制造，适合日常使用。",
    "translatedText": "This is a high-quality product, manufactured with advanced technology, suitable for daily use.",
    "sourceLang": "zh",
    "targetLang": "en",
    "status": 1,
    "translateTime": "2026-02-08T10:00:00",
    "duration": 2500
  }
}
```

## 🎯 DeepSeek V3.2 深度思考模式优势

### 1. 深度语义理解
- ✅ 能够深入理解原文的语义层次
- ✅ 识别隐含的文化内涵和表达意图
- ✅ 理解上下文和语境关系

### 2. 精准文化转译
- ✅ 考虑目标市场的文化背景
- ✅ 进行适当的本地化适配
- ✅ 保持原文的语气和情感色彩

### 3. 高质量输出
- ✅ 转译结果更自然流畅
- ✅ 符合目标市场表达习惯
- ✅ 减少文化误解

## 🔍 故障排查

### 1. API Key 未配置

**错误信息：**
```
DeepSeek API Key 未配置，请在 application.yml 中配置 deepseek.api-key
```

**解决方案：**
- 检查环境变量 `DEEPSEEK_API_KEY` 是否设置
- 检查 `application.yml` 中 `deepseek.api-key` 是否配置

### 2. 模型不支持

**错误信息：**
```
转译失败: 400 Bad Request - Model not found
```

**解决方案：**
- 确认 API Key 对应的账户有权限使用 `deepseek-reasoner` 模型
- 检查 DeepSeek 平台是否已开放 V3.2 深度思考模式
- 如果不可用，可以尝试使用 `deepseek-chat` 模型

### 3. Token 不足

**错误信息：**
```
转译失败: 400 Bad Request - Maximum context length exceeded
```

**解决方案：**
- 减少 `max-tokens` 配置值
- 缩短输入文本长度
- 调整 `reasoning-effort` 为 `low` 或 `medium`

### 4. 配额不足

**错误信息：**
```
转译失败: 429 Too Many Requests
```

**解决方案：**
- 访问 [DeepSeek 余额页面](https://platform.deepseek.com/balance) 充值
- 检查使用量限制
- 稍后重试

## 📊 性能优化建议

### 1. 调整深度思考强度

根据转译复杂度选择合适的强度：

- **简单转译**（产品标题、简短描述）: `low`
- **中等转译**（产品详情、中等长度文案）: `medium` ⭐ **推荐**
- **复杂转译**（长文章、文化敏感内容）: `high`

### 2. 调整最大 Token 数

- **短文本**: 2000-3000 tokens
- **中等文本**: 3000-4000 tokens ⭐ **当前配置**
- **长文本**: 4000-6000 tokens

### 3. 温度参数

- **专业术语转译**: 0.3-0.5（更确定）
- **通用转译**: 0.7 ⭐ **当前配置**
- **创意文案**: 0.8-0.9（更有创造性）

## 🔒 安全建议

1. **保护 API Key**
   - 使用环境变量而非配置文件
   - 不要提交 API Key 到代码仓库
   - 定期轮换 API Key

2. **监控使用量**
   - 定期检查 API 使用量和费用
   - 设置使用量告警
   - 深度思考模式消耗更多 token，注意成本

3. **错误处理**
   - 完善的错误处理和日志记录
   - 监控 API 调用失败率

## ✅ 测试

### 测试转译功能

```powershell
# 设置 API Key
$env:DEEPSEEK_API_KEY="sk-your-api-key-here"

# 启动服务
cd backend
mvn -pl translation-service spring-boot:run

# 测试转译（另一个终端）
.\backend\translation-service\test-deepseek.ps1
```

## 📝 总结

✅ **DeepSeek V3.2 深度思考模式已配置完成！**

- ✅ 使用 `deepseek-reasoner` 模型
- ✅ 配置深度思考强度为 `medium`
- ✅ 优化系统提示词以充分利用深度思考能力
- ✅ API Key 配置项已预留，方便填写

**下一步：**
1. 填写 DeepSeek API Key（环境变量或配置文件）
2. 启动 translation-service
3. 测试转译功能，体验深度思考模式的效果
