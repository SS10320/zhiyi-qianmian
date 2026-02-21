-- 文案版本（结构化内容资产）核心数据表
-- 用于：单条/批量文案生成后的“版本管理、平台适配版本、回滚、审计、合规快照”

USE `zhiyi_qianmian`;

-- 1) 文案资产（一个“内容对象”的主档，类似文档ID）
CREATE TABLE IF NOT EXISTS `copywriting_asset` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `brand_id` BIGINT DEFAULT NULL COMMENT '品牌ID',
  `category` VARCHAR(100) DEFAULT NULL COMMENT '品类（用于战场识别/统计）',
  `battlefield` VARCHAR(50) DEFAULT NULL COMMENT '战场类型',
  `market` VARCHAR(50) DEFAULT NULL COMMENT '目标市场（US/JP/EU等或中文名）',
  `platform` VARCHAR(50) DEFAULT NULL COMMENT '平台（Amazon/TikTok/Instagram等）',
  `asset_type` VARCHAR(50) NOT NULL COMMENT '资产类型（listing_title/bullet_points/description/script/post等）',
  `source_lang` VARCHAR(16) DEFAULT 'zh' COMMENT '源语言',
  `target_lang` VARCHAR(16) DEFAULT 'en' COMMENT '目标语言',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-删除，1-启用',
  `current_version` VARCHAR(20) DEFAULT '1.0.0' COMMENT '当前版本号',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_asset_user_brand` (`user_id`, `brand_id`),
  KEY `idx_asset_market_platform` (`market`, `platform`),
  KEY `idx_asset_category_battlefield` (`category`, `battlefield`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文案资产主档';

-- 2) 文案版本（每次生成/编辑都落一条版本）
CREATE TABLE IF NOT EXISTS `copywriting_version` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `asset_id` BIGINT NOT NULL COMMENT '资产ID',
  `version` VARCHAR(20) NOT NULL COMMENT '版本号（语义化版本）',
  `title` VARCHAR(200) DEFAULT NULL COMMENT '版本标题/备注',
  `content_json` JSON NOT NULL COMMENT '结构化内容（title/bullets/desc/script等）',
  `content_text` MEDIUMTEXT COMMENT '扁平文本（便于搜索/预览）',
  `input_context_json` JSON COMMENT '生成输入（原始文本/品牌档案引用/提示词等）',
  `ai_trace_id` VARCHAR(64) COMMENT 'AI调用追踪ID',
  `created_by` BIGINT COMMENT '创建人ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_version` (`asset_id`, `version`),
  KEY `idx_asset_created_at` (`asset_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文案版本历史';

-- 3) 平台适配版本（同一个文案版本在不同平台的“规格化输出”）
CREATE TABLE IF NOT EXISTS `copywriting_platform_variant` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `asset_id` BIGINT NOT NULL COMMENT '资产ID',
  `base_version` VARCHAR(20) NOT NULL COMMENT '基于的版本号',
  `platform` VARCHAR(50) NOT NULL COMMENT '平台',
  `variant_key` VARCHAR(64) NOT NULL COMMENT '变体键（如amazon_title/amazon_bullets/tiktok_script）',
  `constraints_json` JSON COMMENT '平台约束（长度/条数/禁词等）',
  `output_json` JSON NOT NULL COMMENT '平台输出（结构化）',
  `output_text` MEDIUMTEXT COMMENT '平台输出（纯文本）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_asset_platform_variant` (`asset_id`, `base_version`, `platform`, `variant_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文案平台适配版本';

-- 4) 合规快照（文案版本的合规校验结果固化，便于审计/回溯）
CREATE TABLE IF NOT EXISTS `copywriting_compliance_snapshot` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `asset_id` BIGINT NOT NULL COMMENT '资产ID',
  `version` VARCHAR(20) NOT NULL COMMENT '版本号',
  `market` VARCHAR(50) DEFAULT NULL COMMENT '目标市场',
  `category` VARCHAR(100) DEFAULT NULL COMMENT '品类',
  `platform` VARCHAR(50) DEFAULT NULL COMMENT '平台',
  `is_compliant` TINYINT DEFAULT 1 COMMENT '是否合规：0-否，1-是',
  `compliance_score` INT DEFAULT 100 COMMENT '合规评分',
  `result_json` JSON COMMENT '详细结果（违规列表/建议）',
  `checked_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '校验时间',
  PRIMARY KEY (`id`),
  KEY `idx_snapshot_asset_version` (`asset_id`, `version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文案合规快照';

-- 5) 文案效果事件（用于效果面板的“效果数据”采集，结构化事件流）
CREATE TABLE IF NOT EXISTS `copywriting_effect_event` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `asset_id` BIGINT NOT NULL COMMENT '资产ID',
  `version` VARCHAR(20) NOT NULL COMMENT '版本号',
  `event_type` VARCHAR(50) NOT NULL COMMENT '事件类型（impression/click/add_to_cart/purchase/like/comment/share等）',
  `event_value` DECIMAL(12,4) DEFAULT NULL COMMENT '事件值（如金额）',
  `event_count` INT DEFAULT 1 COMMENT '事件次数',
  `event_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '事件时间',
  `source` VARCHAR(50) DEFAULT NULL COMMENT '来源（platform_api/manual/import）',
  `extra_json` JSON COMMENT '扩展字段',
  PRIMARY KEY (`id`),
  KEY `idx_effect_asset_time` (`asset_id`, `event_time`),
  KEY `idx_effect_type` (`event_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文案效果事件';

