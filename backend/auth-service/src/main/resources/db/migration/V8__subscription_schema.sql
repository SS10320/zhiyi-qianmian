-- From docker/init-sql/subscription_schema.sql (USE removed for Flyway)
-- SaaS 订阅套餐体系

CREATE TABLE IF NOT EXISTS `saas_plan` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `plan_code` VARCHAR(50) NOT NULL COMMENT '套餐编码（free/standard/enterprise）',
  `plan_name` VARCHAR(100) NOT NULL COMMENT '套餐名称',
  `description` TEXT COMMENT '说明',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_code` (`plan_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SaaS 套餐定义';

CREATE TABLE IF NOT EXISTS `saas_plan_feature` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_code` VARCHAR(50) NOT NULL COMMENT '套餐编码',
  `feature_key` VARCHAR(100) NOT NULL COMMENT '功能键（如 translation.batch / analytics.panel）',
  `enabled` TINYINT DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_feature` (`plan_code`, `feature_key`),
  KEY `idx_feature_key` (`feature_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐功能权限';

CREATE TABLE IF NOT EXISTS `saas_plan_quota` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_code` VARCHAR(50) NOT NULL COMMENT '套餐编码',
  `quota_key` VARCHAR(100) NOT NULL COMMENT '配额键（如 ai.calls.monthly）',
  `quota_limit` BIGINT NOT NULL COMMENT '配额上限（-1 表示无限）',
  `period` VARCHAR(20) DEFAULT 'monthly' COMMENT '周期：monthly/none',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_quota` (`plan_code`, `quota_key`),
  KEY `idx_quota_key` (`quota_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐资源配额';

CREATE TABLE IF NOT EXISTS `user_subscription` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `plan_code` VARCHAR(50) NOT NULL COMMENT '当前套餐编码',
  `status` VARCHAR(20) DEFAULT 'active' COMMENT 'active/expired/cancelled',
  `start_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '生效时间',
  `end_at` DATETIME DEFAULT NULL COMMENT '到期时间（NULL 表示长期）',
  `auto_renew` TINYINT DEFAULT 0 COMMENT '是否自动续费（占位）',
  `extra_json` JSON COMMENT '扩展字段（如合同号、企业信息）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_active` (`user_id`, `status`),
  KEY `idx_user_plan` (`user_id`, `plan_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户订阅';

CREATE TABLE IF NOT EXISTS `user_quota_usage` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `quota_key` VARCHAR(100) NOT NULL,
  `period` VARCHAR(20) DEFAULT 'monthly',
  `period_start` DATE NOT NULL,
  `period_end` DATE NOT NULL,
  `used` BIGINT DEFAULT 0,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_quota_period` (`user_id`, `quota_key`, `period_start`, `period_end`),
  KEY `idx_user_quota` (`user_id`, `quota_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户配额使用统计';

