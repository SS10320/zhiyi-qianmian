-- GDPR / CCPA 合规与跨境同步相关核心数据表
-- 目标：同意管理、数据主体请求（导出/删除）、跨境传输记录、审计日志

USE `zhiyi_qianmian`;

-- 1) 用户同意记录（Consent）
CREATE TABLE IF NOT EXISTS `privacy_consent` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `consent_type` VARCHAR(50) NOT NULL COMMENT '同意类型（privacy_policy/marketing/cross_border_transfer/cookies等）',
  `consent_version` VARCHAR(32) NOT NULL COMMENT '同意版本号',
  `is_granted` TINYINT DEFAULT 1 COMMENT '是否同意：0-否，1-是',
  `granted_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '同意时间',
  `revoked_at` DATETIME COMMENT '撤回时间',
  `source` VARCHAR(50) COMMENT '来源（web/app/api/import）',
  `ip` VARCHAR(64) COMMENT 'IP',
  `user_agent` VARCHAR(255) COMMENT 'UA',
  `extra_json` JSON COMMENT '扩展字段',
  PRIMARY KEY (`id`),
  KEY `idx_consent_user_type` (`user_id`, `consent_type`),
  KEY `idx_consent_granted` (`is_granted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='隐私同意记录（GDPR/CCPA）';

-- 2) 数据主体请求（DSAR）：导出/删除/更正等
CREATE TABLE IF NOT EXISTS `data_subject_request` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `request_type` VARCHAR(50) NOT NULL COMMENT '请求类型（export/delete/rectify/access/opt_out）',
  `status` VARCHAR(30) DEFAULT 'pending' COMMENT '状态（pending/in_progress/completed/rejected）',
  `market` VARCHAR(50) COMMENT '适用市场（EU/US/CA等）',
  `reason` TEXT COMMENT '请求说明',
  `requested_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `completed_at` DATETIME COMMENT '完成时间',
  `result_location` VARCHAR(500) COMMENT '导出文件位置（如对象存储URL/路径）',
  `result_hash` VARCHAR(128) COMMENT '导出结果hash（审计）',
  `extra_json` JSON COMMENT '扩展字段',
  PRIMARY KEY (`id`),
  KEY `idx_dsar_user` (`user_id`),
  KEY `idx_dsar_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据主体请求（GDPR/CCPA DSAR）';

-- 3) 跨境数据传输记录（Cross-border Transfer Log）
CREATE TABLE IF NOT EXISTS `cross_border_transfer_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '用户ID（若涉及个人数据）',
  `brand_id` BIGINT COMMENT '品牌ID',
  `data_type` VARCHAR(50) NOT NULL COMMENT '数据类型（profile/copywriting/analytics/log等）',
  `source_region` VARCHAR(50) NOT NULL COMMENT '源区域（CN/EU/US等）',
  `target_region` VARCHAR(50) NOT NULL COMMENT '目标区域（CN/EU/US等）',
  `legal_basis` VARCHAR(50) COMMENT '法律依据（consent/contract/legitimate_interest等）',
  `purpose` VARCHAR(200) COMMENT '传输目的（例如：日本市场文案本地化适配）',
  `data_status` VARCHAR(30) COMMENT '数据状态（masked/unmasked/aggregated）',
  `storage_mode` VARCHAR(30) DEFAULT 'cache' COMMENT '存储方式（cache/persistent/none）；EU/US默认cache非持久化',
  `safeguard` VARCHAR(100) COMMENT '保障措施（SCC/DPA/Encryption等）',
  `payload_fingerprint` VARCHAR(128) COMMENT '传输内容指纹（不存明文）',
  `transferred_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '传输时间',
  `status` VARCHAR(30) DEFAULT 'success' COMMENT '状态（success/blocked/failed）',
  `blocked_reason` TEXT COMMENT '阻断原因',
  `extra_json` JSON COMMENT '扩展字段',
  PRIMARY KEY (`id`),
  KEY `idx_transfer_user` (`user_id`),
  KEY `idx_transfer_regions` (`source_region`, `target_region`),
  KEY `idx_transfer_time` (`transferred_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='跨境数据传输记录（审计）';

-- 4) 隐私审计日志（Privacy Audit Log）
CREATE TABLE IF NOT EXISTS `privacy_audit_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `actor_user_id` BIGINT COMMENT '操作者用户ID',
  `action` VARCHAR(50) NOT NULL COMMENT '动作（read/export/delete/update/consent_change）',
  `resource_type` VARCHAR(50) NOT NULL COMMENT '资源类型（user/brand/copywriting/compliance_rule等）',
  `resource_id` VARCHAR(64) COMMENT '资源ID（字符串）',
  `market` VARCHAR(50) COMMENT '市场',
  `ip` VARCHAR(64) COMMENT 'IP',
  `user_agent` VARCHAR(255) COMMENT 'UA',
  `result` VARCHAR(20) DEFAULT 'success' COMMENT '结果（success/denied/failed）',
  `detail_json` JSON COMMENT '详情',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '时间',
  PRIMARY KEY (`id`),
  KEY `idx_audit_actor` (`actor_user_id`),
  KEY `idx_audit_resource` (`resource_type`, `resource_id`),
  KEY `idx_audit_time` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='隐私审计日志';

