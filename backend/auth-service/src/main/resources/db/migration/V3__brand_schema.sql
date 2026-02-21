-- From docker/init-sql/brand_schema.sql (USE removed for Flyway)
-- 品牌风格中枢相关表结构

-- 品牌表（扩展）
ALTER TABLE `brand` 
ADD COLUMN `profile_json` JSON COMMENT '品牌档案JSON',
ADD COLUMN `current_version` VARCHAR(20) DEFAULT '1.0.0' COMMENT '当前版本号',
ADD COLUMN `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
ADD COLUMN `is_default` TINYINT DEFAULT 0 COMMENT '是否默认品牌：0-否，1-是';

-- 品牌版本历史表
CREATE TABLE IF NOT EXISTS `brand_version` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `brand_id` BIGINT NOT NULL COMMENT '品牌ID',
  `version` VARCHAR(20) NOT NULL COMMENT '版本号',
  `profile_json` JSON NOT NULL COMMENT '品牌档案JSON',
  `change_log` TEXT COMMENT '变更说明',
  `created_by` BIGINT COMMENT '创建人ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_brand_version` (`brand_id`, `version`),
  KEY `idx_brand_id` (`brand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌版本历史表';

-- 品牌风格模板表
CREATE TABLE IF NOT EXISTS `brand_style_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_name` VARCHAR(100) NOT NULL COMMENT '模板名称',
  `style_type` VARCHAR(50) NOT NULL COMMENT '风格类型',
  `industry` VARCHAR(50) COMMENT '适用行业',
  `template_json` JSON NOT NULL COMMENT '模板JSON',
  `description` TEXT COMMENT '模板描述',
  `is_system` TINYINT DEFAULT 0 COMMENT '是否系统模板：0-否，1-是',
  `usage_count` INT DEFAULT 0 COMMENT '使用次数',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_style_type` (`style_type`),
  KEY `idx_industry` (`industry`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌风格模板表';

