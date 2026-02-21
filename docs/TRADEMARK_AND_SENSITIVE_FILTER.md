# 第三模块第四步：商标冲突检索与敏感信息过滤

## 1. 目标
- 在文案生成/发布前进行 **商标近似冲突初筛**
- 在文案进入 AI/跨境链路前后进行 **敏感信息（PII）检测与脱敏**
- 与现有合规模块联动：可选复用 `SensitiveWordFilter(Trie)` 做法规敏感词命中

## 2. 商标冲突检索（MVP）

### 2.1 数据表
- 脚本：`docker/init-sql/trademark_schema.sql`
- 表：`trademark_registry`
  - `name`：商标名
  - `name_norm`：规范化名（小写/去符号/去空白）
  - `jurisdiction`：法域（US/EU/CN/JP…）
  - `nice_class`：尼斯分类

### 2.2 API
- `POST /trademark/search`
  - 请求：`TrademarkSearchRequest`（query/jurisdiction/niceClass/limit）
  - 返回：命中列表（含 `similarity` 与 `conflictLevel`）

说明：
- 当前为**初筛**：本地库 `like` 候选 + Levenshtein 相似度排序
- 后续可扩展：接入 USPTO/EUIPO/J-PlatPat 等官方检索 API 或第三方数据源同步

## 3. 敏感信息过滤（PII + 合规敏感词）

### 3.1 能力
- PII 检测（MVP）：
  - email
  - phone（宽松国际/国内格式）
  - 中国身份证（15/18位）
  - 地址弱提示（含“地址/收货/街/路/号/楼/室”等片段）
- 脱敏输出（可选）：将命中段替换为占位符（`[EMAIL]/[PHONE]/[ID]/[ADDRESS]`）
- 合规敏感词（可选）：当 `includeComplianceSensitiveWords=true` 时，按 market/category 加载 `compliance_rule_library`，构建 Trie 后命中为 `compliance_word`

### 3.2 API
- `POST /sensitive/filter`
  - 请求：`SensitiveFilterRequest`
    - `text`
    - `returnMaskedText`：是否返回脱敏文本
    - `includeComplianceSensitiveWords`：是否包含合规敏感词匹配
    - `market/category`：仅在 includeComplianceSensitiveWords=true 时必填
  - 返回：`SensitiveFilterResponse`
    - `hasSensitive`
    - `maskedText`
    - `hits[]`（命中列表：type/位置/建议/规则信息）

## 4. 推荐接入点（业务链路）
- **文案生成前**：先跑 `/sensitive/filter`（returnMaskedText=true），确保输入提示词/原文不携带 PII
- **文案生成后**：对输出再跑一次 `/sensitive/filter` + `/trademark/search`（对品牌名/系列名/标题候选词）
- **合规模块**：仍由 `/compliance/check` 做深度法规校验；敏感过滤用于“先拦截/先脱敏”

