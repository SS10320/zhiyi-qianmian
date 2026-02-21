# 元数据驱动的数据结构设计文档

## 一、设计概述

元数据驱动的数据结构是"智译千面"的核心架构设计，通过元数据定义和配置，实现多品类、多市场的动态适配，无需修改代码即可支持新的品类和市场。

### 核心优势
1. **动态扩展** - 通过配置即可支持新品类、新市场
2. **灵活适配** - 不同品类、市场使用不同的数据结构
3. **统一管理** - 集中管理元数据配置
4. **降低耦合** - 业务逻辑与数据结构解耦

## 二、元数据模型设计

### 2.1 元数据表（Metadata）

存储元数据定义，包括：
- 元数据类型（品类配置、市场配置、字段定义等）
- 元数据名称和描述
- 元数据配置（JSON格式）

### 2.2 字段定义表（FieldDefinition）

存储字段定义，包括：
- 字段名称、类型、约束
- 字段在不同市场/品类下的配置
- 字段验证规则

### 2.3 品类配置表（CategoryConfig）

存储品类配置，包括：
- 品类名称、描述
- 品类专属字段
- 品类转译规则
- 品类合规要求

### 2.4 市场配置表（MarketConfig）

存储市场配置，包括：
- 市场名称、描述
- 市场专属字段
- 市场合规规则
- 市场文化适配规则

### 2.5 适配规则表（AdaptationRule）

存储适配规则，包括：
- 源品类/市场
- 目标品类/市场
- 适配规则（字段映射、转换规则等）

## 三、元数据结构示例

### 3.1 品类元数据示例

```json
{
  "categoryCode": "CLOTHING",
  "categoryName": "服装",
  "fields": [
    {
      "fieldCode": "size",
      "fieldName": "尺码",
      "fieldType": "string",
      "required": true,
      "marketConfigs": {
        "美国": {
          "fieldName": "Size",
          "values": ["XS", "S", "M", "L", "XL"],
          "required": true
        },
        "日本": {
          "fieldName": "サイズ",
          "values": ["XS", "S", "M", "L", "XL"],
          "required": true
        }
      }
    },
    {
      "fieldCode": "material",
      "fieldName": "材质",
      "fieldType": "string",
      "required": true
    }
  ],
  "translationRules": {
    "battlefield": "高感知身份型",
    "keywords": ["fashion", "style", "design"]
  },
  "complianceRules": {
    "requiredCertifications": [],
    "forbiddenWords": []
  }
}
```

### 3.2 市场元数据示例

```json
{
  "marketCode": "US",
  "marketName": "美国",
  "language": "en",
  "currency": "USD",
  "fields": [
    {
      "fieldCode": "price",
      "fieldName": "Price",
      "fieldType": "decimal",
      "format": "currency",
      "currency": "USD"
    },
    {
      "fieldCode": "shipping",
      "fieldName": "Shipping",
      "fieldType": "string",
      "required": false
    }
  ],
  "complianceRules": {
    "regulations": ["FDA", "FTC"],
    "requiredFields": ["price", "shipping"]
  },
  "culturalAdaptation": {
    "dateFormat": "MM/DD/YYYY",
    "numberFormat": "1,234.56",
    "currencySymbol": "$"
  }
}
```

### 3.3 适配规则示例

```json
{
  "ruleCode": "CLOTHING_US_TO_JP",
  "sourceCategory": "CLOTHING",
  "sourceMarket": "US",
  "targetCategory": "CLOTHING",
  "targetMarket": "JP",
  "fieldMappings": [
    {
      "sourceField": "size",
      "targetField": "size",
      "transformation": "direct"
    },
    {
      "sourceField": "price",
      "targetField": "price",
      "transformation": "currency_conversion",
      "params": {
        "from": "USD",
        "to": "JPY",
        "rate": 150
      }
    }
  ],
  "translationRules": {
    "battlefield": "高感知身份型",
    "styleAdjustment": "日式简约风格"
  }
}
```

## 四、动态适配流程

```
输入数据（品类A + 市场X）
  ↓
加载品类元数据（品类A）
  ↓
加载市场元数据（市场X）
  ↓
应用适配规则
  ├─ 字段映射
  ├─ 数据转换
  └─ 格式适配
  ↓
输出适配后数据（品类A + 市场Y）
```

## 五、元数据管理功能

### 5.1 品类管理
- 创建/更新/删除品类配置
- 管理品类专属字段
- 配置品类转译规则

### 5.2 市场管理
- 创建/更新/删除市场配置
- 管理市场专属字段
- 配置市场合规规则

### 5.3 适配规则管理
- 创建/更新/删除适配规则
- 配置字段映射
- 配置数据转换规则

## 六、API接口设计

### 6.1 元数据管理接口

```
GET /api/metadata/categories - 获取品类列表
GET /api/metadata/categories/{code} - 获取品类配置
POST /api/metadata/categories - 创建品类配置
PUT /api/metadata/categories/{code} - 更新品类配置
DELETE /api/metadata/categories/{code} - 删除品类配置

GET /api/metadata/markets - 获取市场列表
GET /api/metadata/markets/{code} - 获取市场配置
POST /api/metadata/markets - 创建市场配置
PUT /api/metadata/markets/{code} - 更新市场配置
DELETE /api/metadata/markets/{code} - 删除市场配置
```

### 6.2 动态适配接口

```
POST /api/metadata/adapt
{
  "sourceCategory": "CLOTHING",
  "sourceMarket": "US",
  "targetCategory": "CLOTHING",
  "targetMarket": "JP",
  "data": {
    "size": "M",
    "price": 50.00,
    "material": "Cotton"
  }
}
```

## 七、技术实现

### 7.1 核心类

- `MetadataService` - 元数据管理服务
- `CategoryMetadataService` - 品类元数据服务
- `MarketMetadataService` - 市场元数据服务
- `AdaptationService` - 动态适配服务
- `FieldMapper` - 字段映射器

### 7.2 数据转换

- 字段类型转换
- 数据格式转换
- 货币转换
- 单位转换

## 八、使用示例

### 8.1 获取品类配置

```bash
GET /api/metadata/categories/CLOTHING
```

### 8.2 获取市场配置

```bash
GET /api/metadata/markets/US
```

### 8.3 动态适配

```bash
POST /api/metadata/adapt
{
  "sourceCategory": "CLOTHING",
  "sourceMarket": "US",
  "targetCategory": "CLOTHING",
  "targetMarket": "JP",
  "data": {
    "size": "M",
    "price": 50.00
  }
}
```

响应：
```json
{
  "code": 200,
  "data": {
    "size": "M",
    "price": 7500.00,
    "priceCurrency": "JPY"
  }
}
```
