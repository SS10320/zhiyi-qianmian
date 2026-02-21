# 第三模块第三步：AES-256 加密存储与跨境同步合规（GDPR/CCPA）

## 1. AES-256 加密存储（建议 AES-256-GCM）

### 1.1 采用 AES-256-GCM 的原因
- **机密性 + 完整性**：GCM 自带认证标签（TAG），可检测篡改
- **工程实践成熟**：适合“应用层加密存储”

### 1.2 密钥管理（必须）
- **环境变量**：`APP_AES256_KEY_B64`
  - 内容为 **32字节随机密钥** 的 Base64
  - 示例（生成方式，勿复用示例值）：

```bash
# 生成 32 bytes key 并输出 base64
python - << 'PY'
import os,base64
print(base64.b64encode(os.urandom(32)).decode())
PY
```

### 1.3 密文格式约定
- 输出：`Base64( IV(12 bytes) || CIPHERTEXT+TAG )`
- AAD（可选）：建议使用 `tenant/user/field` 等上下文，增强防剪切粘贴安全性

### 1.4 代码落点
- `backend/common/src/main/java/com/zhiyiqianmian/common/security/AesGcmCrypto.java`
- `backend/common/src/main/java/com/zhiyiqianmian/common/security/CryptoKeyProvider.java`
- `backend/common/src/main/java/com/zhiyiqianmian/common/security/EncryptedField.java`

## 2. 跨境同步合规（GDPR/CCPA）数据结构

### 2.1 目标
- 对跨境同步做**合法性依据**记录（legal basis）
- 做**可审计**（谁在什么时候把什么类型的数据从哪个区域同步到哪个区域）
- 支持 DSAR（数据主体请求）：导出/删除/访问/opt-out

### 2.2 核心数据表（脚本）
脚本：`docker/init-sql/gdpr_ccpa_schema.sql`

- `privacy_consent`：同意记录（含版本/撤回）
- `data_subject_request`：数据主体请求（导出/删除等）
- `cross_border_transfer_log`：跨境传输记录（不存明文，存指纹）
- `privacy_audit_log`：隐私审计日志（操作留痕）

## 3. 你接下来要做的两步（建议）

### 3.1 执行数据库脚本
- 新增/更新：
  - `docker/init-sql/gdpr_ccpa_schema.sql`

### 3.2 选择“加密字段清单”（按你的业务敏感等级）
建议优先：
- `sys_user.email`、`sys_user.phone`
- `brand.profile_json`（如包含可识别个人信息/或商业敏感策略）
- `copywriting_version.content_text`（文案版本扁平文本，业务核心数据）
- `copywriting_platform_variant.output_text`（面向平台投放的纯文本输出，业务核心数据）

已落地（业务链路已接入 AES-256-GCM）：
- `brand-service`
  - `brand.profile_json`
  - `brand_version.profile_json`
- `translation-service`
  - `translation_record.source_text`
  - `translation_record.translated_text`
  - `copywriting_version.content_text`
  - `copywriting_platform_variant.output_text`

说明：
- 以上字段采用 `AES-256-GCM` 应用层加密存储，密钥来自 `APP_AES256_KEY_B64`
- 跨境审计（`cross_border_transfer_log`）不存明文，只存指纹（SHA-256 Base64）

