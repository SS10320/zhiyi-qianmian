# 合规校验模块设计文档

## 一、功能概述

合规校验模块是"智译千面"的核心安全功能，通过搭建全球合规规则库，实现敏感词过滤与违规提示，为高风险品类出海提供全链路合规保障。

### 核心能力
1. **全球合规规则库** - 覆盖主要市场的合规规则
2. **敏感词过滤** - 实时检测和过滤敏感词汇
3. **违规提示** - 详细的违规信息和修复建议
4. **合规评分** - 内容合规度评分
5. **规则管理** - 合规规则的增删改查

## 二、合规规则库设计

### 2.1 规则分类

#### 按市场分类
- 美国（FDA、FTC等）
- 欧盟（CE、EU MDR等）
- 日本（厚生劳动省、食品标签法等）
- 其他市场

#### 按品类分类
- 食品
- 母婴用品
- 美妆个护
- 医疗器械
- 保健品
- 其他高风险品类

#### 按规则类型分类
- **禁用词（Forbidden Words）** - 绝对禁止使用的词汇
- **限制词（Restricted Words）** - 需要特定条件才能使用
- **要求词（Required Words）** - 必须包含的词汇
- **认证要求（Certification Requirements）** - 需要相关认证

### 2.2 规则结构

```json
{
  "ruleId": "RULE_001",
  "market": "欧盟",
  "category": "医疗器械",
  "ruleType": "forbidden_word",
  "ruleContent": "治疗",
  "replacementTerm": "辅助改善",
  "regulationSource": "EU MDR",
  "severity": "high",
  "description": "欧盟医疗器械法规禁止使用'治疗'等医疗声明",
  "effectiveDate": "2021-05-26",
  "expiryDate": null
}
```

## 三、敏感词过滤

### 3.1 过滤策略

1. **精确匹配** - 完全匹配敏感词
2. **模糊匹配** - 包含敏感词（可配置）
3. **上下文检测** - 结合上下文判断是否违规
4. **同义词检测** - 检测敏感词的同义词

### 3.2 过滤流程

```
输入文本
  ↓
规则库匹配
  ├─ 禁用词检测
  ├─ 限制词检测
  └─ 要求词检测
  ↓
违规结果汇总
  ├─ 违规位置定位
  ├─ 违规类型识别
  └─ 修复建议生成
  ↓
输出合规报告
```

## 四、违规提示功能

### 4.1 提示内容

- **违规位置** - 精确到字符位置
- **违规类型** - 禁用词/限制词/要求词缺失
- **违规原因** - 详细的法规说明
- **修复建议** - 具体的替代表述
- **严重程度** - 高/中/低
- **合规评分** - 0-100分

### 4.2 提示格式

```json
{
  "isCompliant": false,
  "complianceScore": 65,
  "violations": [
    {
      "type": "forbidden_word",
      "position": [10, 15],
      "violatedText": "治疗",
      "ruleId": "RULE_001",
      "severity": "high",
      "reason": "欧盟医疗器械法规禁止使用医疗声明",
      "suggestion": "建议替换为'辅助改善'",
      "regulationSource": "EU MDR"
    }
  ],
  "warnings": [
    {
      "type": "restricted_word",
      "text": "美白",
      "message": "此词汇需要相关认证才能使用"
    }
  ]
}
```

## 五、合规规则库覆盖

### 5.1 美国市场

- **FDA** - 食品、药品、医疗器械
- **FTC** - 广告宣传规范
- **CPSC** - 消费品安全

### 5.2 欧盟市场

- **EU MDR** - 医疗器械法规
- **CSAR** - 化妆品法规
- **EU Food Law** - 食品法规

### 5.3 日本市场

- **厚生劳动省** - 药品、医疗器械
- **食品标签法** - 食品标签要求
- **药事法** - 药品相关

## 六、API接口设计

### 6.1 合规校验接口

```
POST /api/compliance/check
{
  "text": "待校验文本",
  "market": "欧盟",
  "category": "医疗器械",
  "platform": "Amazon"
}
```

### 6.2 批量校验接口

```
POST /api/compliance/batch-check
{
  "items": [
    {"text": "文本1", "market": "欧盟", "category": "医疗器械"},
    {"text": "文本2", "market": "美国", "category": "食品"}
  ]
}
```

### 6.3 规则管理接口

```
GET /api/compliance/rules - 获取规则列表
POST /api/compliance/rules - 创建规则
PUT /api/compliance/rules/{id} - 更新规则
DELETE /api/compliance/rules/{id} - 删除规则
```

## 七、技术实现

### 7.1 核心类

- `ComplianceRule` - 合规规则实体
- `ComplianceChecker` - 合规校验器
- `SensitiveWordFilter` - 敏感词过滤器
- `ViolationDetector` - 违规检测器
- `ComplianceReport` - 合规报告

### 7.2 校验算法

1. **Trie树** - 高效敏感词匹配
2. **正则表达式** - 复杂规则匹配
3. **上下文分析** - 语义理解
4. **规则优先级** - 多规则冲突处理

## 八、使用示例

### 8.1 单文本校验

```bash
POST /api/compliance/check
{
  "text": "本产品可以治疗高血压",
  "market": "欧盟",
  "category": "医疗器械"
}
```

响应：
```json
{
  "code": 200,
  "data": {
    "isCompliant": false,
    "complianceScore": 40,
    "violations": [
      {
        "type": "forbidden_word",
        "violatedText": "治疗",
        "severity": "high",
        "suggestion": "建议替换为'辅助改善'"
      }
    ]
  }
}
```

### 8.2 批量校验

```bash
POST /api/compliance/batch-check
{
  "items": [
    {"text": "天然食材，均衡营养", "market": "美国", "category": "食品"},
    {"text": "FDA认证，安全无毒", "market": "美国", "category": "医疗器械"}
  ]
}
```

## 九、合规评分规则

### 9.1 评分计算

- **基础分**: 100分
- **禁用词违规**: -50分/个
- **限制词违规**: -20分/个
- **要求词缺失**: -10分/个
- **最低分**: 0分

### 9.2 合规等级

- **90-100分**: 完全合规
- **70-89分**: 基本合规（有警告）
- **50-69分**: 部分违规（需要修改）
- **0-49分**: 严重违规（必须修改）

## 十、规则更新机制

### 10.1 自动更新

- 定期同步各市场法规更新
- 自动识别新法规要求
- 更新规则库

### 10.2 手动更新

- 管理员手动添加规则
- 用户反馈违规案例
- 专家审核规则
