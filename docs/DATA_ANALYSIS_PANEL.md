# 数据辅助分析面板设计文档

## 一、功能概述

 数据辅助分析面板是"智译千面"的三大核心功能之一，通过对接市场、竞品、效果数据，实现可视化展示与优化建议输出，为品牌化出海提供数据驱动的决策支持。

### 核心能力
1. **市场数据分析** - 目标市场趋势、用户需求、文化热点
2. **竞品数据分析** - 竞品表现、策略对比、差异化机会
3. **效果数据分析** - 转译效果、转化率、用户反馈
4. **可视化展示** - 图表、仪表盘、趋势分析
5. **优化建议输出** - 基于数据的智能建议

## 二、数据结构设计

### 2.1 市场数据

**数据来源**:
- 目标市场趋势数据
- 用户搜索热词
- 文化热点事件
- 平台政策变化

**数据维度**:
- 时间维度（日/周/月）
- 市场维度（美国/日本/欧洲等）
- 品类维度
- 关键词维度

### 2.2 竞品数据

**数据来源**:
- 竞品Listing数据
- 竞品关键词布局
- 竞品转化率
- 竞品价格策略

**数据维度**:
- 竞品品牌
- 品类
- 平台
- 时间

### 2.3 效果数据

**数据来源**:
- 转译记录数据
- 用户使用反馈
- 转化率数据
- A/B测试结果

**数据维度**:
- 品牌维度
- 战场维度
- 时间维度
- 平台维度

## 三、可视化展示

### 3.1 市场分析仪表盘

- **趋势图表**: 市场热度趋势、关键词搜索趋势
- **热力图**: 不同市场的品类热度分布
- **词云图**: 热门关键词展示
- **时间序列**: 市场变化趋势

### 3.2 竞品分析仪表盘

- **对比图表**: 竞品关键词对比、价格对比
- **雷达图**: 竞品综合实力对比
- **排名列表**: 竞品排名变化
- **策略分析**: 竞品转译策略分析

### 3.3 效果分析仪表盘

- **转化率图表**: 不同战场的转化率对比
- **使用统计**: 转译使用量统计
- **满意度评分**: 用户反馈评分
- **优化建议**: 基于数据的优化建议

## 四、优化建议输出

### 4.1 市场优化建议

- 热门关键词建议
- 市场趋势预警
- 文化热点提醒
- 平台政策变化通知

### 4.2 竞品优化建议

- 关键词优化建议
- 价格策略建议
- 差异化定位建议
- 转译策略建议

### 4.3 效果优化建议

- 转译质量优化
- 战场策略调整
- 品牌风格优化
- 平台适配优化

## 五、API接口设计

### 5.1 市场数据接口

```
GET /api/data/market/trends
GET /api/data/market/keywords
GET /api/data/market/hotspots
```

### 5.2 竞品数据接口

```
GET /api/data/competitor/list
GET /api/data/competitor/analysis
GET /api/data/competitor/comparison
```

### 5.3 效果数据接口

```
GET /api/data/effect/statistics
GET /api/data/effect/conversion
GET /api/data/effect/feedback
```

### 5.4 可视化数据接口

```
GET /api/data/visualization/dashboard
GET /api/data/visualization/charts
```

### 5.5 优化建议接口

```
GET /api/data/suggestions/market
GET /api/data/suggestions/competitor
GET /api/data/suggestions/effect
```

## 六、技术实现

### 6.1 数据采集

- 定时任务采集市场数据
- 爬虫采集竞品数据（合规）
- 内部系统收集效果数据

### 6.2 数据分析

- 统计分析服务
- 趋势分析算法
- 对比分析算法

### 6.3 可视化

- 返回前端图表所需的数据格式
- 支持多种图表类型（折线图、柱状图、饼图、雷达图等）

### 6.4 优化建议

- 基于规则的建议生成
- 基于机器学习的建议优化（可选）

## 七、数据模型设计

### 7.1 市场数据表

```sql
market_data
- id: 主键
- market: 目标市场
- category: 品类
- keyword: 关键词
- search_volume: 搜索量
- trend: 趋势（上升/下降/平稳）
- date: 日期
```

### 7.2 竞品数据表

```sql
competitor_data
- id: 主键
- competitor_name: 竞品名称
- category: 品类
- platform: 平台
- keyword_strategy: 关键词策略（JSON）
- price_range: 价格区间
- rating: 评分
- review_count: 评论数
- update_time: 更新时间
```

### 7.3 效果数据表

```sql
effect_data
- id: 主键
- brand_id: 品牌ID
- battlefield: 战场类型
- translation_count: 转译次数
- conversion_rate: 转化率
- satisfaction_score: 满意度评分
- date: 日期
```

### 7.4 优化建议表

```sql
optimization_suggestion
- id: 主键
- user_id: 用户ID
- brand_id: 品牌ID
- suggestion_type: 建议类型（market/competitor/effect）
- suggestion_content: 建议内容
- priority: 优先级
- status: 状态（未读/已读/已采纳）
- create_time: 创建时间
```

## 八、使用示例

### 8.1 获取市场趋势数据

```bash
GET /api/data/market/trends?market=美国&category=服装&days=30
```

响应：
```json
{
  "code": 200,
  "data": {
    "trends": [
      {"date": "2024-01-01", "searchVolume": 1000, "trend": "上升"},
      {"date": "2024-01-02", "searchVolume": 1200, "trend": "上升"}
    ],
    "hotKeywords": ["retro Chinese street style", "indie designer"],
    "culturalHotspots": ["Y2K fashion revival", "sustainable fashion"]
  }
}
```

### 8.2 获取竞品分析

```bash
GET /api/data/competitor/analysis?category=服装&market=美国
```

响应：
```json
{
  "code": 200,
  "data": {
    "competitors": [
      {
        "name": "竞品A",
        "keywords": ["street style", "urban fashion"],
        "priceRange": "$50-$100",
        "rating": 4.5,
        "strategy": "高感知身份型"
      }
    ],
    "suggestions": [
      "建议使用'retro Chinese street style'关键词",
      "价格定位建议：$40-$90"
    ]
  }
}
```

### 8.3 获取效果统计

```bash
GET /api/data/effect/statistics?brandId=1&startDate=2024-01-01&endDate=2024-01-31
```

响应：
```json
{
  "code": 200,
  "data": {
    "totalTranslations": 1000,
    "conversionRate": 0.15,
    "satisfactionScore": 4.2,
    "battlefieldStats": {
      "高感知身份型": {"count": 400, "conversionRate": 0.18},
      "专业信任型": {"count": 300, "conversionRate": 0.12}
    },
    "suggestions": [
      "高感知身份型战场转化率较高，建议增加该类型内容",
      "专业信任型战场需要优化关键词策略"
    ]
  }
}
```

## 九、可视化图表类型

### 9.1 市场分析图表

- **折线图**: 市场趋势变化
- **柱状图**: 不同市场对比
- **词云图**: 热门关键词
- **热力图**: 市场热度分布

### 9.2 竞品分析图表

- **雷达图**: 竞品综合对比
- **散点图**: 价格-评分分布
- **柱状图**: 关键词使用对比
- **折线图**: 排名变化趋势

### 9.3 效果分析图表

- **饼图**: 战场使用分布
- **折线图**: 转化率趋势
- **柱状图**: 满意度评分
- **仪表盘**: 综合指标展示

## 十、优化建议生成规则

### 10.1 市场优化建议规则

1. **关键词建议**: 搜索量上升且竞争度低的关键词
2. **趋势预警**: 市场热度下降超过20%时预警
3. **热点提醒**: 检测到文化热点事件时提醒
4. **政策通知**: 平台政策变化时通知

### 10.2 竞品优化建议规则

1. **关键词优化**: 竞品使用但自身未使用的关键词
2. **价格建议**: 基于竞品价格分布建议
3. **差异化**: 识别竞品薄弱环节
4. **策略建议**: 基于竞品策略对比

### 10.3 效果优化建议规则

1. **质量优化**: 转化率低于平均值的战场
2. **策略调整**: 使用频率低但转化率高的战场
3. **风格优化**: 基于用户反馈优化品牌风格
4. **平台适配**: 不同平台效果差异分析