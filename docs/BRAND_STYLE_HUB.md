# 品牌风格中枢实现文档

## 一、功能概述

品牌风格中枢是"智译千面"的核心功能之一，负责管理品牌档案、风格参数、转译规则等，为智能转译提供品牌调性支持。

### 核心功能
1. ✅ **品牌档案JSON Schema** - 完整的品牌档案数据结构
2. ✅ **风格参数录入** - 支持手动录入和模板选择
3. ✅ **智能生成** - 根据品牌信息自动生成品牌档案
4. ✅ **版本管理** - 完整的版本历史和回滚功能

## 二、品牌档案结构

### 2.1 JSON Schema设计

品牌档案采用JSON格式存储，包含以下核心部分：

```json
{
  "brandInfo": {
    "name": "品牌名称",
    "industry": "行业",
    "targetMarket": ["目标市场"],
    "brandSlogan": "品牌口号",
    "brandStory": "品牌故事"
  },
  "styleProfile": {
    "styleType": "风格类型",
    "tone": {
      "formality": "正式程度",
      "warmth": "温度感",
      "energy": "活力程度"
    },
    "personality": ["品牌个性"],
    "keywords": ["关键词"]
  },
  "translationRules": {
    "sentenceLength": "句子长度",
    "punctuationStyle": "标点风格",
    "culturalAdaptation": {
      "useLocalExamples": true,
      "adaptUnits": true,
      "adaptDateFormats": true
    }
  },
  "platformSettings": {
    "amazon": { ... },
    "ebay": { ... }
  },
  "metadata": {
    "version": "版本号",
    "createdBy": "创建人",
    "createdAt": "创建时间"
  }
}
```

详细Schema定义见：[BRAND_SCHEMA.md](./BRAND_SCHEMA.md)

## 三、API接口

### 3.1 品牌管理接口

#### 创建品牌
```
POST /api/brand
Content-Type: application/json
Authorization: Bearer {token}

{
  "name": "品牌名称",
  "description": "品牌描述",
  "styleType": "专业信任型",  // 可选，用于智能生成
  "industry": "电商",          // 可选，用于智能生成
  "useTemplate": false,        // 是否使用模板
  "templateId": 1             // 模板ID（如果使用模板）
}
```

#### 更新品牌
```
PUT /api/brand/{id}
Content-Type: application/json
Authorization: Bearer {token}

{
  "name": "新名称",
  "profile": { ... },         // 完整的品牌档案
  "changeLog": "更新说明"
}
```

#### 获取品牌详情
```
GET /api/brand/{id}
Authorization: Bearer {token}
```

#### 获取品牌列表
```
GET /api/brand/list
Authorization: Bearer {token}
```

#### 删除品牌
```
DELETE /api/brand/{id}
Authorization: Bearer {token}
```

### 3.2 版本管理接口

#### 获取版本历史
```
GET /api/brand/{id}/versions
Authorization: Bearer {token}
```

#### 回滚到指定版本
```
POST /api/brand/{id}/rollback/{version}
Authorization: Bearer {token}
```

### 3.3 模板接口

#### 获取模板列表
```
GET /api/brand/template/list?styleType=专业信任型&industry=电商
```

#### 获取模板详情
```
GET /api/brand/template/{id}
```

## 四、智能生成功能

### 4.1 生成规则

系统根据以下信息智能生成品牌档案：

1. **品牌名称** → 推断行业（可选）
2. **行业类型** → 推荐风格类型
3. **风格类型** → 生成语调、个性、关键词
4. **目标市场** → 推荐文化适配规则

### 4.2 风格类型推荐

| 行业 | 推荐风格类型 |
|------|------------|
| 电商 | 性价比导向型 |
| 时尚 | 高感知身份型 |
| 3C数码 | 创新科技型 |
| 家居 | 情感共鸣型 |
| 美妆 | 情感共鸣型 |
| 食品 | 情感共鸣型 |

### 4.3 生成示例

```json
// 输入
{
  "name": "智选家居",
  "industry": "家居",
  "styleType": "情感共鸣型"
}

// 自动生成
{
  "brandInfo": {
    "name": "智选家居",
    "industry": "家居",
    "targetMarket": ["美国", "日本", "欧洲"]
  },
  "styleProfile": {
    "styleType": "情感共鸣型",
    "tone": {
      "formality": "半正式",
      "warmth": "温暖",
      "energy": "高活力"
    },
    "personality": ["温暖", "亲切", "人性化"],
    "keywords": ["情感", "故事", "温暖", "舒适", "实用", "品质"]
  },
  "translationRules": {
    "sentenceLength": "中等",
    "punctuationStyle": "标准",
    "culturalAdaptation": {
      "useLocalExamples": true,
      "adaptUnits": true,
      "adaptDateFormats": true
    }
  }
}
```

## 五、版本管理

### 5.1 版本号规则

- **格式**: `主版本.次版本.修订版本` (如: 1.0.0, 1.1.0, 2.0.0)
- **主版本**: 风格类型改变
- **次版本**: 新增重要功能（如平台设置）
- **修订版本**: 小修改（如调整关键词）

### 5.2 版本历史

每次更新品牌档案都会：
1. 保存当前版本到版本历史表
2. 计算新版本号
3. 更新品牌当前版本

### 5.3 版本回滚

支持回滚到任意历史版本：
1. 查找指定版本
2. 恢复品牌档案
3. 创建新版本记录

## 六、数据库设计

### 6.1 品牌表（brand）

```sql
- id: 主键
- user_id: 用户ID
- name: 品牌名称
- style: 风格类型（冗余字段，便于查询）
- description: 品牌描述
- profile_json: 品牌档案JSON（核心字段）
- current_version: 当前版本号
- status: 状态
- is_default: 是否默认品牌
```

### 6.2 品牌版本表（brand_version）

```sql
- id: 主键
- brand_id: 品牌ID
- version: 版本号
- profile_json: 品牌档案JSON
- change_log: 变更说明
- created_by: 创建人
- created_at: 创建时间
```

### 6.3 品牌风格模板表（brand_style_template）

```sql
- id: 主键
- template_name: 模板名称
- style_type: 风格类型
- industry: 适用行业
- template_json: 模板JSON
- description: 模板描述
- is_system: 是否系统模板
- usage_count: 使用次数
```

## 七、使用示例

### 7.1 创建品牌（智能生成）

```bash
curl -X POST http://localhost:8080/api/brand \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "name": "智选家居",
    "industry": "家居",
    "styleType": "情感共鸣型"
  }'
```

### 7.2 创建品牌（使用模板）

```bash
curl -X POST http://localhost:8080/api/brand \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "name": "智选家居",
    "useTemplate": true,
    "templateId": 3
  }'
```

### 7.3 更新品牌档案

```bash
curl -X PUT http://localhost:8080/api/brand/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "profile": {
      "styleProfile": {
        "styleType": "高感知身份型",
        "keywords": ["高端", "精致", "优雅"]
      }
    },
    "changeLog": "调整品牌定位为高端"
  }'
```

### 7.4 查看版本历史

```bash
curl http://localhost:8080/api/brand/1/versions \
  -H "Authorization: Bearer {token}"
```

### 7.5 回滚版本

```bash
curl -X POST http://localhost:8080/api/brand/1/rollback/1.0.0 \
  -H "Authorization: Bearer {token}"
```

## 八、技术实现

### 8.1 核心类

- `BrandService` - 品牌服务，处理业务逻辑
- `BrandProfileGenerator` - 品牌档案生成器
- `BrandController` - 品牌控制器
- `BrandProfileDTO` - 品牌档案DTO

### 8.2 关键方法

- `generateProfile()` - 智能生成品牌档案
- `calculateNextVersion()` - 计算版本号
- `saveVersion()` - 保存版本历史
- `rollbackToVersion()` - 版本回滚

## 九、后续优化

1. **AI增强生成** - 使用LLaMA 3分析品牌描述，自动提取风格特征
2. **风格推荐** - 基于相似品牌推荐风格
3. **批量导入** - 支持Excel批量导入品牌
4. **风格测试** - 提供风格预览和测试功能
5. **统计分析** - 品牌使用统计和效果分析
