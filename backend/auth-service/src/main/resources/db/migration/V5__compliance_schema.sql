-- From docker/init-sql/compliance_schema.sql (USE removed for Flyway)
-- 合规校验模块相关表结构

CREATE TABLE IF NOT EXISTS `compliance_rule_library` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_code` VARCHAR(50) UNIQUE COMMENT '规则编码',
  `target_market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `category` VARCHAR(100) NOT NULL COMMENT '品类',
  `rule_type` VARCHAR(50) NOT NULL COMMENT '规则类型（forbidden_word/restricted_word/required_word/certification）',
  `rule_content` VARCHAR(500) NOT NULL COMMENT '规则内容（禁用词/限制词/要求词）',
  `replacement_term` VARCHAR(500) COMMENT '替代表述',
  `regulation_source` VARCHAR(200) COMMENT '法规来源',
  `severity` VARCHAR(20) DEFAULT 'medium' COMMENT '严重程度（high/medium/low）',
  `description` TEXT COMMENT '规则描述',
  `example_violation` TEXT COMMENT '违规示例',
  `example_compliant` TEXT COMMENT '合规示例',
  `priority` INT DEFAULT 0 COMMENT '优先级',
  `effective_date` DATE COMMENT '生效日期',
  `expiry_date` DATE COMMENT '失效日期',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否有效：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_market_category` (`target_market`, `category`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_active` (`is_active`),
  KEY `idx_rule_code` (`rule_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合规规则库表';

CREATE TABLE IF NOT EXISTS `compliance_check_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '用户ID',
  `brand_id` BIGINT COMMENT '品牌ID',
  `text_content` TEXT NOT NULL COMMENT '校验文本',
  `market` VARCHAR(50) COMMENT '目标市场',
  `category` VARCHAR(100) COMMENT '品类',
  `platform` VARCHAR(50) COMMENT '平台',
  `is_compliant` TINYINT DEFAULT 0 COMMENT '是否合规：0-否，1-是',
  `compliance_score` INT COMMENT '合规评分（0-100）',
  `violation_count` INT DEFAULT 0 COMMENT '违规数量',
  `warning_count` INT DEFAULT 0 COMMENT '警告数量',
  `check_result` JSON COMMENT '校验结果详情（JSON格式）',
  `checked_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '校验时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_brand` (`user_id`, `brand_id`),
  KEY `idx_market_category` (`market`, `category`),
  KEY `idx_checked_at` (`checked_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合规校验记录表';

CREATE TABLE IF NOT EXISTS `compliance_violation_case` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_id` BIGINT NOT NULL COMMENT '规则ID',
  `violation_text` TEXT NOT NULL COMMENT '违规文本',
  `violation_context` TEXT COMMENT '违规上下文',
  `suggested_fix` TEXT COMMENT '建议修复',
  `user_id` BIGINT COMMENT '用户ID',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-待处理，1-已处理，2-已忽略',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_rule_id` (`rule_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规案例表';

