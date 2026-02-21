# 品牌分析API说明

## ✅ 已创建的后端接口

### POST `/api/translation/brand/analyze`

**功能**: 分析品牌信息并使用 DeepSeek 判断战场类型

**请求体** (`BrandAnalysisRequest`):
```json
{
  "targetMarket": "US",
  "platforms": ["Amazon", "TikTok Shop"],
  "storeName": "店铺名称",
  "brandName": "品牌名称",
  "mainCategory": "apparel_footwear",
  "amazon": {
    "sellerId": "xxx",
    "site": "US",
    "categories": ["Clothing"],
    "listingUrl": "https://..."
  },
  "tiktok": {
    "country": "US",
    "contentType": "短视频"
  },
  "skuName": "代表性SKU名称",
  "sellingPoints": ["卖点1", "卖点2", "卖点3"],
  "materials": "材质/参数/认证",
  "operationGoal": "quick_launch"
}
```

**响应体** (`BrandAnalysisResponse`):
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "battlefield": "identity_expressive",
    "battlefieldLabel": "高感知身份表达型",
    "confidence": 0.86,
    "reasoning": "判定依据说明...",
    "strategies": [
      "策略1",
      "策略2"
    ],
    "complianceTips": "合规提示信息（可选）",
    "brandId": null
  }
}
```

## 四大战场信息

### 1. 高感知身份表达型 (identity_expressive)
- **适用**: 服装、配饰、美妆、时尚用品
- **关键词**: 裙、鞋、包、妆、口红、时尚、气质、风格、审美

### 2. 场景生活型 (lifestyle_scene)
- **适用**: 家居、日用、母婴、宠物、户外休闲
- **关键词**: 家居、婴儿、儿童、宠物、户外、露营

### 3. 功能增值体验型 (functional_value)
- **适用**: 3C、小家电、工具、运动健身
- **关键词**: 手机、电脑、耳机、电饭煲、运动、健身

### 4. 专业功能信任型 (professional_trust)
- **适用**: 医疗、安防、工业、汽车
- **关键词**: 医疗、认证、FDA、CE、ISO、工业、安防、汽车

## AI判断逻辑

1. **调用 DeepSeek API** 进行智能分析
2. **解析 AI 响应**，提取战场类型、置信度、判定依据等
3. **备用方案**: 如果 AI 解析失败，使用基于关键词的简单判断

## 前端调用

前端已配置为调用 `/api/translation/brand/analyze`（通过 Vite proxy 转发到 `http://localhost:8081/api/translation/brand/analyze`）

**注意**: 由于前端 proxy 配置为 `http://localhost:8081`（auth-service），而品牌分析API在 `translation-service` (8082)，需要：

1. **方案1**: 修改前端 proxy，添加 translation-service 的路由
2. **方案2**: 在 gateway 中配置路由（如果 gateway 运行）
3. **方案3**: 修改前端直接调用 `http://localhost:8082/api/translation/brand/analyze`

## 需要配置

1. **DeepSeek API Key**: 确保 `translation-service` 的 `application.yml` 中配置了 `deepseek.api-key`
2. **服务运行**: 确保 `translation-service` (8082) 正在运行

## 测试步骤

1. 启动 `translation-service`:
   ```powershell
   cd backend
   mvn -pl translation-service spring-boot:run
   ```

2. 测试 API:
   ```powershell
   $body = @{
     targetMarket = "US"
     platforms = @("Amazon")
     storeName = "测试店铺"
     brandName = "测试品牌"
     mainCategory = "apparel_footwear"
     skuName = "改良旗袍连衣裙"
     sellingPoints = @("显瘦", "气质", "东方韵味")
     operationGoal = "quick_launch"
   } | ConvertTo-Json
   
   Invoke-RestMethod -Uri "http://localhost:8082/api/translation/brand/analyze" -Method Post -Body $body -ContentType "application/json"
   ```
