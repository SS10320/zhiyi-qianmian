# Copywriting Version Service（文案版本服务）

## 1. 目标
- 将 `copywriting_asset / copywriting_version / copywriting_platform_variant` 落到可用业务链路（创建资产、版本管理、平台输出变体）
- 对核心字段做 **AES-256-GCM 加密存储**
- 对“面向目标市场节点的文案输出”写入 **跨境传输审计日志**（默认 `contract`，EU/US 仅 cache）

## 2. 加密字段（已接入）
- `copywriting_version.content_text`：AES-256-GCM 加密存储（AAD=`copywriting:asset:{assetId}`）
- `copywriting_platform_variant.output_text`：AES-256-GCM 加密存储（AAD=`copywriting:variant:{assetId}:{baseVersion}:{variantKey}`）

密钥：
- 环境变量：`APP_AES256_KEY_B64`（32 bytes 随机 key 的 Base64）

## 3. 跨境审计写入规则（已接入）
当创建平台变体（平台规格化输出）时，写 `cross_border_transfer_log`：
- `data_type=copywriting`
- `source_region=CN`
- `target_region={market}`（示例：JP/US/EU）
- `legal_basis=contract`
- `purpose={market}市场文案平台适配输出`
- `data_status=masked`
- `storage_mode=cache`
- `payload_fingerprint=SHA-256(Base64)`（不存明文）

## 4. API（translation-service）
Controller：`/copywriting`

### 4.1 创建资产
- `POST /copywriting/assets`

请求：`CopywritingAssetCreateRequest`

### 4.2 查询资产
- `GET /copywriting/assets/{id}`

### 4.3 创建版本（加密 content_text）
- `POST /copywriting/versions`

请求：`CopywritingVersionCreateRequest`

### 4.4 列出版本（返回时解密 content_text）
- `GET /copywriting/assets/{assetId}/versions`

### 4.5 创建平台变体（加密 output_text + 写跨境审计）
- `POST /copywriting/variants`

请求：`CopywritingVariantCreateRequest`

### 4.6 列出平台变体（返回时解密 output_text）
- `GET /copywriting/assets/{assetId}/variants?baseVersion=1.0.0`

