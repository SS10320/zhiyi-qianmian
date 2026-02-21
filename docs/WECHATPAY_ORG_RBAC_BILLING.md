# 微信支付 + 组织权限 + 计费链路（MVP）

## 1. 为什么要做组织（org）维度计费
多账号协同场景下，订阅与配额应绑定到“团队/组织”，而不是单个用户：
- 组织内多个账号共享同一订阅套餐与配额
- 权限（RBAC）控制谁能邀请成员、谁能管理计费

## 2. 数据库
脚本：`docker/init-sql/org_rbac_billing_wechatpay_schema.sql`

核心表：
- 组织与协作：`org`、`org_member`
- RBAC：`rbac_role`、`rbac_permission`、`rbac_role_permission`、`rbac_member_role`
- 组织订阅与用量：`org_subscription`、`org_quota_usage`
- 计费/支付：`billing_order`、`wechatpay_transaction`

## 3. 组织协同 API（auth-service）
- `POST /org/create`：创建组织
- `POST /org/invite`：生成邀请 token（MVP 不发邮件）
- `POST /org/join`：通过 token 加入组织
- `GET /org/{orgId}/members`：成员列表
- `POST /org/role/assign`：授予角色（owner/admin/member/viewer）

## 4. 订阅与配额（org 升级）
`SubscriptionService` 增加了组织级查询与校验：
- `getCurrentOrgSubscription(orgId)`
- `checkEntitlementForOrg(orgId, checkType, key, amount)`

> 说明：现有 userId 版本的 API 仍保留兼容，后续可逐步迁移调用方到 orgId。

## 5. 微信支付 V3（MVP）
### 配置
在 `auth-service` 的 `application.yml` 中新增 `wechatpay.*`，推荐通过环境变量注入：
- `WECHATPAY_MCH_ID`
- `WECHATPAY_APP_ID`
- `WECHATPAY_API_V3_KEY`
- `WECHATPAY_MCH_SERIAL_NO`
- `WECHATPAY_PRIVATE_KEY_PATH`
- `WECHATPAY_NOTIFY_URL`

### API
Base：`/pay/wechat`

- `POST /pay/wechat/native/prepay`：NATIVE 预下单，返回 `code_url`（生成二维码）
- `POST /pay/wechat/notify`：回调（MVP：接收“已解密后的 JSON”）

### 订单状态流转
- 下单：创建 `billing_order(status=created)`
- 支付成功回调：写入/更新 `wechatpay_transaction`，并将 `billing_order` 更新为 `paid`

## 6. 下一步（建议）
- 回调改为“接收微信原始回调 + 验签 + resource 解密”（当前 MVP 用解密后的 JSON 占位）
- 将订阅购买/续费逻辑与 `billing_order(biz_type=subscription, biz_ref=plan_code)` 串起来，支付成功后落库 `org_subscription`
- 在 Gateway 或各服务接入点统一做 RBAC 权限校验（如 `billing.manage`）

