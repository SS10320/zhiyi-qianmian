-- From docker/init-sql/translation_schema.sql (USE removed for Flyway)
-- 智能文化转译引擎相关表结构

-- 亚文化语义库表
CREATE TABLE IF NOT EXISTS `subculture_semantic_library` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `source_term` VARCHAR(200) NOT NULL COMMENT '源词汇（中文）',
  `target_market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `subculture_type` VARCHAR(100) COMMENT '圈层类型（街头文化、可持续时尚等）',
  `translated_term` VARCHAR(500) NOT NULL COMMENT '转译结果',
  `usage_scenario` VARCHAR(200) COMMENT '使用场景',
  `is_forbidden` TINYINT DEFAULT 0 COMMENT '是否禁忌：0-否，1-是',
  `forbidden_reason` TEXT COMMENT '禁忌原因',
  `usage_count` INT DEFAULT 0 COMMENT '使用次数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_source_term` (`source_term`),
  KEY `idx_target_market` (`target_market`),
  KEY `idx_subculture_type` (`subculture_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='亚文化语义库表';

-- 专业术语库表
CREATE TABLE IF NOT EXISTS `professional_term_library` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `source_term` VARCHAR(200) NOT NULL COMMENT '术语（中文）',
  `industry_field` VARCHAR(100) NOT NULL COMMENT '行业领域',
  `target_market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `standard_translation` VARCHAR(500) NOT NULL COMMENT '标准转译',
  `industry_standard` VARCHAR(100) COMMENT '行业标准（ASTM、DIN等）',
  `parameter_requirement` TEXT COMMENT '参数要求',
  `usage_count` INT DEFAULT 0 COMMENT '使用次数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_source_term` (`source_term`),
  KEY `idx_industry_field` (`industry_field`),
  KEY `idx_target_market` (`target_market`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业术语库表';

-- 地域化场景库表
CREATE TABLE IF NOT EXISTS `regional_scene_library` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `scene_type` VARCHAR(100) NOT NULL COMMENT '场景类型',
  `target_market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `scene_description` TEXT NOT NULL COMMENT '场景描述',
  `applicable_category` VARCHAR(100) COMMENT '适用品类',
  `emotion_keywords` VARCHAR(500) COMMENT '情感关键词（逗号分隔）',
  `usage_count` INT DEFAULT 0 COMMENT '使用次数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_scene_type` (`scene_type`),
  KEY `idx_target_market` (`target_market`),
  KEY `idx_category` (`applicable_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地域化场景库表';

-- 合规规则库表
CREATE TABLE IF NOT EXISTS `compliance_rule_library` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `target_market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `category` VARCHAR(100) NOT NULL COMMENT '品类',
  `rule_type` VARCHAR(50) NOT NULL COMMENT '规则类型（forbidden_word/restricted_word/requirement）',
  `rule_content` VARCHAR(500) NOT NULL COMMENT '规则内容（禁用词/限制词/要求）',
  `replacement_term` VARCHAR(500) COMMENT '替代表述',
  `regulation_source` VARCHAR(200) COMMENT '法规来源',
  `effective_date` DATE COMMENT '生效日期',
  `expiry_date` DATE COMMENT '失效日期',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否有效：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_target_market` (`target_market`),
  KEY `idx_category` (`category`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合规规则库表';

-- 战场分类映射表
CREATE TABLE IF NOT EXISTS `battlefield_category_mapping` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category` VARCHAR(100) NOT NULL COMMENT '品类',
  `battlefield_type` VARCHAR(50) NOT NULL COMMENT '战场类型',
  `priority` INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）',
  `description` TEXT COMMENT '说明',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_battlefield` (`category`, `battlefield_type`),
  KEY `idx_category` (`category`),
  KEY `idx_battlefield` (`battlefield_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='战场分类映射表';

