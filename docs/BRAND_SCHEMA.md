# 品牌档案 JSON Schema 设计文档

## 一、品牌档案结构

品牌档案采用JSON格式存储，包含品牌的基本信息、风格参数、转译规则等。

### 1.1 完整Schema定义

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "title": "品牌档案",
  "description": "智译千面品牌风格中枢 - 品牌档案JSON Schema",
  "properties": {
    "brandInfo": {
      "type": "object",
      "description": "品牌基本信息",
      "properties": {
        "name": {
          "type": "string",
          "description": "品牌名称"
        },
        "industry": {
          "type": "string",
          "description": "所属行业",
          "enum": ["电商", "时尚", "3C数码", "家居", "美妆", "食品", "其他"]
        },
        "targetMarket": {
          "type": "array",
          "description": "目标市场",
          "items": {
            "type": "string",
            "enum": ["美国", "日本", "欧洲", "东南亚", "其他"]
          }
        },
        "brandSlogan": {
          "type": "string",
          "description": "品牌口号"
        },
        "brandStory": {
          "type": "string",
          "description": "品牌故事"
        }
      },
      "required": ["name"]
    },
    "styleProfile": {
      "type": "object",
      "description": "风格画像",
      "properties": {
        "styleType": {
          "type": "string",
          "description": "风格类型",
          "enum": ["专业信任型", "高感知身份型", "情感共鸣型", "性价比导向型", "创新科技型", "其他"]
        },
        "tone": {
          "type": "object",
          "description": "语调特征",
          "properties": {
            "formality": {
              "type": "string",
              "description": "正式程度",
              "enum": ["正式", "半正式", "非正式", "随意"]
            },
            "warmth": {
              "type": "string",
              "description": "温度感",
              "enum": ["温暖", "中性", "冷静", "专业"]
            },
            "energy": {
              "type": "string",
              "description": "活力程度",
              "enum": ["高活力", "中等活力", "低活力", "沉稳"]
            }
          }
        },
        "personality": {
          "type": "array",
          "description": "品牌个性标签",
          "items": {
            "type": "string"
          },
          "examples": ["专业", "创新", "可靠", "时尚", "环保", "高端"]
        },
        "colorPalette": {
          "type": "array",
          "description": "品牌色彩",
          "items": {
            "type": "string"
          }
        },
        "keywords": {
          "type": "array",
          "description": "品牌关键词",
          "items": {
            "type": "string"
          }
        }
      },
      "required": ["styleType"]
    },
    "translationRules": {
      "type": "object",
      "description": "转译规则",
      "properties": {
        "preferredTerms": {
          "type": "object",
          "description": "偏好术语",
          "additionalProperties": {
            "type": "string"
          }
        },
        "forbiddenTerms": {
          "type": "array",
          "description": "禁用词汇",
          "items": {
            "type": "string"
          }
        },
        "sentenceLength": {
          "type": "string",
          "description": "句子长度偏好",
          "enum": ["短句", "中等", "长句", "混合"]
        },
        "punctuationStyle": {
          "type": "string",
          "description": "标点风格",
          "enum": ["简洁", "标准", "丰富"]
        },
        "culturalAdaptation": {
          "type": "object",
          "description": "文化适配规则",
          "properties": {
            "useLocalExamples": {
              "type": "boolean",
              "description": "使用本地化案例"
            },
            "adaptUnits": {
              "type": "boolean",
              "description": "适配单位制式"
            },
            "adaptDateFormats": {
              "type": "boolean",
              "description": "适配日期格式"
            }
          }
        }
      }
    },
    "platformSettings": {
      "type": "object",
      "description": "平台设置",
      "properties": {
        "amazon": {
          "type": "object",
          "description": "Amazon平台设置",
          "properties": {
            "titleMaxLength": {
              "type": "integer",
              "description": "标题最大长度",
              "default": 200
            },
            "bulletPointCount": {
              "type": "integer",
              "description": "要点数量",
              "default": 5
            },
            "descriptionStyle": {
              "type": "string",
              "enum": ["简洁", "详细", "营销型"]
            }
          }
        },
        "ebay": {
          "type": "object",
          "description": "eBay平台设置"
        },
        "shopify": {
          "type": "object",
          "description": "Shopify平台设置"
        }
      }
    },
    "metadata": {
      "type": "object",
      "description": "元数据",
      "properties": {
        "version": {
          "type": "string",
          "description": "版本号",
          "pattern": "^\\d+\\.\\d+\\.\\d+$"
        },
        "createdBy": {
          "type": "string",
          "description": "创建人"
        },
        "createdAt": {
          "type": "string",
          "format": "date-time",
          "description": "创建时间"
        },
        "updatedBy": {
          "type": "string",
          "description": "更新人"
        },
        "updatedAt": {
          "type": "string",
          "format": "date-time",
          "description": "更新时间"
        }
      }
    }
  },
  "required": ["brandInfo", "styleProfile", "metadata"]
}
```

### 1.2 简化版Schema（用于快速录入）

```json
{
  "brandInfo": {
    "name": "品牌名称",
    "industry": "电商",
    "targetMarket": ["美国", "日本"]
  },
  "styleProfile": {
    "styleType": "专业信任型",
    "tone": {
      "formality": "正式",
      "warmth": "中性",
      "energy": "中等活力"
    },
    "personality": ["专业", "可靠"],
    "keywords": ["质量", "服务", "信任"]
  },
  "translationRules": {
    "sentenceLength": "中等",
    "punctuationStyle": "标准"
  }
}
```

## 二、风格类型说明

### 2.1 专业信任型
- **特点**: 强调专业性、可靠性、权威性
- **适用**: B2B、工业品、专业服务
- **语调**: 正式、客观、专业
- **关键词**: 专业、可靠、权威、认证、标准

### 2.2 高感知身份型
- **特点**: 强调品牌价值、身份象征、高端定位
- **适用**: 奢侈品、高端品牌
- **语调**: 优雅、精致、尊贵
- **关键词**: 尊贵、独特、精致、品味、身份

### 2.3 情感共鸣型
- **特点**: 强调情感连接、故事性、人性化
- **适用**: 快消品、生活方式品牌
- **语调**: 温暖、亲切、有感染力
- **关键词**: 情感、故事、温暖、共鸣、人性

### 2.4 性价比导向型
- **特点**: 强调价值、实惠、实用性
- **适用**: 大众消费品、电商平台
- **语调**: 直接、清晰、实惠
- **关键词**: 实惠、性价比、实用、优惠、价值

### 2.5 创新科技型
- **特点**: 强调创新、科技感、未来感
- **适用**: 科技产品、智能设备
- **语调**: 现代、前沿、科技感
- **关键词**: 创新、科技、智能、前沿、未来

## 三、使用示例

### 3.1 电商品牌示例

```json
{
  "brandInfo": {
    "name": "智选家居",
    "industry": "家居",
    "targetMarket": ["美国", "欧洲"],
    "brandSlogan": "让家更智能"
  },
  "styleProfile": {
    "styleType": "性价比导向型",
    "tone": {
      "formality": "半正式",
      "warmth": "温暖",
      "energy": "中等活力"
    },
    "personality": ["实用", "可靠", "实惠"],
    "keywords": ["实用", "性价比", "质量", "便捷"]
  },
  "translationRules": {
    "sentenceLength": "中等",
    "punctuationStyle": "标准",
    "culturalAdaptation": {
      "useLocalExamples": true,
      "adaptUnits": true,
      "adaptDateFormats": true
    }
  },
  "platformSettings": {
    "amazon": {
      "titleMaxLength": 200,
      "bulletPointCount": 5,
      "descriptionStyle": "详细"
    }
  },
  "metadata": {
    "version": "1.0.0",
    "createdBy": "admin",
    "createdAt": "2024-01-01T00:00:00Z"
  }
}
```

### 3.2 高端品牌示例

```json
{
  "brandInfo": {
    "name": "臻品美妆",
    "industry": "美妆",
    "targetMarket": ["日本", "欧洲"],
    "brandSlogan": "臻于至美"
  },
  "styleProfile": {
    "styleType": "高感知身份型",
    "tone": {
      "formality": "正式",
      "warmth": "中性",
      "energy": "低活力"
    },
    "personality": ["精致", "高端", "优雅"],
    "keywords": ["精致", "高端", "优雅", "品质"]
  },
  "translationRules": {
    "sentenceLength": "长句",
    "punctuationStyle": "丰富"
  }
}
```

## 四、版本管理

品牌档案支持版本管理，每次修改都会创建新版本：

- **版本号格式**: `主版本.次版本.修订版本` (如: 1.0.0, 1.1.0, 2.0.0)
- **版本类型**:
  - 主版本: 重大变更（如风格类型改变）
  - 次版本: 功能增加（如新增平台设置）
  - 修订版本: 小修改（如调整关键词）

## 五、智能生成规则

系统可以根据以下信息智能生成品牌档案：

1. **品牌名称** → 推断行业
2. **行业类型** → 推荐风格类型
3. **目标市场** → 推荐文化适配规则
4. **已有描述** → 提取关键词和个性标签
