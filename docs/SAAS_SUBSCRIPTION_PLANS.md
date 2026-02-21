# 第四模块 4.1：SaaS 订阅套餐体系（免费/标准/企业）

## 1. 目标
- 以 **套餐（plan）** 为核心，配置：
  - **功能权限（feature）**：哪些模块可用
  - **资源配额（quota）**：调用次数/字符数/品牌数等限制
- 以 **用户订阅（subscription）** 为落点，支持：
  - 查询当前订阅
  - 变更套餐
  - 权限/配额校验与配额扣减（供业务链路接入）

## 2. 数据库脚本
- `docker/init-sql/subscription_schema.sql`

表：
- `saas_plan`：套餐定义
- `saas_plan_feature`：套餐功能权限
- `saas_plan_quota`：套餐资源配额（`quota_limit=-1` 表示无限）
- `user_subscription`：用户订阅（active/expired/cancelled）
- `user_quota_usage`：用户配额使用（按月滚动）

## 3. 默认套餐（可改）
### 3.1 免费版（free）
- 功能：`brand.style_hub`、`translation.single`、`compliance.check`
- 关闭：`translation.batch`、`analytics.panel`
- 配额：
  - `ai.calls.monthly=200`
  - `translation.chars.monthly=200000`
  - `brands.max=1`

### 3.2 标准版（standard）
- 功能：开启 `translation.batch`、`analytics.panel`
- 配额：
  - `ai.calls.monthly=5000`
  - `translation.chars.monthly=5000000`
  - `brands.max=10`

### 3.3 企业版（enterprise）
- 功能：全开（含 `team.members` 示例）
- 配额：
  - `ai.calls.monthly=-1`（无限）
  - `translation.chars.monthly=-1`（无限）
  - `brands.max=-1`（无限）

## 4. API（auth-service）
Base：`/saas`

- `GET /saas/plans`：列出套餐（含功能与配额）
- `GET /saas/subscription/{userId}`：查询用户当前订阅（无记录默认 free）
- `POST /saas/subscribe`：订阅/变更套餐（MVP：直接替换 active）
- `POST /saas/entitlement/check`：权限/配额校验（不扣减）
- `POST /saas/quota/consume`：配额扣减（业务成功后调用）

接入建议：
- 在“生成文案/调用AI/批量任务”等入口，先调用 `entitlement/check`
- 成功执行后再调用 `quota/consume`

