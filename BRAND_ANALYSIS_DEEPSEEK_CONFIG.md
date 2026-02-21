# 品牌分析 DeepSeek API Key 配置指南

## ✅ 已创建的独立配置

已为品牌分析功能创建了独立的 DeepSeek API Key 配置，避免与翻译服务混淆。

## 配置位置

**文件**: `backend/translation-service/src/main/resources/application.yml`

```yaml
# 品牌分析专用的 DeepSeek API 配置（独立配置，避免与翻译服务混淆）
brand-analysis:
  deepseek:
    api-key: ${BRAND_ANALYSIS_DEEPSEEK_API_KEY:}  # 品牌分析专用 API Key，从环境变量读取
    model: deepseek-chat          # 品牌分析使用的模型（可独立配置）
    temperature: 0.7              # 控制输出的随机性
    max-tokens: 4000              # 最大生成token数
    reasoning-effort: medium      # 深度思考强度（如果使用 reasoner 模型）
```

## 配置方式

### 方式1：环境变量（推荐）

设置 Windows 环境变量：

```powershell
# 设置用户级别的环境变量（永久）
[System.Environment]::SetEnvironmentVariable("BRAND_ANALYSIS_DEEPSEEK_API_KEY", "你的API Key", "User")

# 设置当前进程的环境变量（立即生效）
$env:BRAND_ANALYSIS_DEEPSEEK_API_KEY = "你的API Key"
```

### 方式2：直接在 application.yml 中配置（不推荐，仅用于测试）

```yaml
brand-analysis:
  deepseek:
    api-key: sk-your-api-key-here  # 直接填写 API Key（不推荐用于生产环境）
```

## 已创建的独立客户端

**文件**: `backend/translation-service/src/main/java/com/zhiyiqianmian/translation/client/BrandAnalysisDeepSeekClient.java`

- ✅ 独立的 DeepSeek 客户端类
- ✅ 使用独立的配置项 `brand-analysis.deepseek.*`
- ✅ 不会与翻译服务使用的 `DeepSeekClient` 混淆

## 配置说明

### 环境变量名称
- **品牌分析**: `BRAND_ANALYSIS_DEEPSEEK_API_KEY`
- **翻译服务**: `DEEPSEEK_API_KEY`

### 配置项对比

| 功能 | 配置前缀 | 环境变量 | 客户端类 |
|------|---------|---------|---------|
| 翻译服务 | `deepseek.*` | `DEEPSEEK_API_KEY` | `DeepSeekClient` |
| 品牌分析 | `brand-analysis.deepseek.*` | `BRAND_ANALYSIS_DEEPSEEK_API_KEY` | `BrandAnalysisDeepSeekClient` |

## 使用方式

1. **设置环境变量**:
   ```powershell
   [System.Environment]::SetEnvironmentVariable("BRAND_ANALYSIS_DEEPSEEK_API_KEY", "你的API Key", "User")
   ```

2. **重启 translation-service**:
   ```powershell
   cd backend
   mvn -pl translation-service spring-boot:run
   ```

3. **验证配置**:
   - 查看启动日志，确认没有 "品牌分析 DeepSeek API Key 未配置" 的错误
   - 测试品牌登记功能，提交表单后应该能正常调用 DeepSeek API

## 注意事项

1. **API Key 安全**:
   - 不要将 API Key 提交到代码仓库
   - 优先使用环境变量配置
   - 生产环境建议使用配置中心（如 Nacos）

2. **服务重启**:
   - 设置环境变量后，需要重启 `translation-service` 才能生效

3. **配置验证**:
   - 如果 API Key 未配置，服务启动时不会报错
   - 但在调用品牌分析接口时会抛出异常

## 测试配置

设置环境变量后，可以通过以下方式验证：

```powershell
# 检查环境变量
[System.Environment]::GetEnvironmentVariable("BRAND_ANALYSIS_DEEPSEEK_API_KEY", "User")
```

如果返回你的 API Key，说明配置成功。
