# 第四模块 4.2：增值服务模块（商标筛查、行业包、数据洞察报告）

## 1. 目标
提供可运营的“增值服务”闭环：
- 商品目录（可配置、可上架/下架）
- 下单（MVP：先模拟已支付）
- 交付记录（可查询交付状态与结果）

## 2. 数据库
脚本：`docker/init-sql/value_added_services_schema.sql`

表：
- `value_added_service`：增值服务商品目录
- `value_added_order`：增值服务订单
- `value_added_delivery`：交付记录（结果以 JSON 存储）

## 3. 内置服务定义（可调整）
- `trademark_screening`：商标筛查（初筛）
- `industry_pack`：行业包（语义库 + 合规模板）
- `insight_report`：数据洞察报告（定制）

## 4. API（auth-service）
Base：`/va`

- `GET /va/services`：获取可购买的增值服务列表
- `POST /va/orders`：创建订单（MVP：直接进入 paid 并生成交付记录）
- `GET /va/orders/{orderNo}`：查询订单
- `GET /va/orders/{orderNo}/delivery`：查询最新交付结果

## 5. 交付策略（当前为 MVP 占位）
目前 `result_payload_json` 为占位信息，便于先跑通运营闭环；后续建议：
- `trademark_screening`：联动 `translation-service` 的 `/trademark/search` 输出真实命中列表与风险等级
- `industry_pack`：联动 4.1 的 `SubscriptionService` 写入“行业包 entitlement”（或在 metadata/semantic 库中解锁对应资源）
- `insight_report`：联动 `data-service` 生成报告并在 `result_payload_json` 写入下载链接/摘要

