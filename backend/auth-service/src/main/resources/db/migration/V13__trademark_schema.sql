-- From docker/init-sql/trademark_schema.sql (USE removed for Flyway)
-- 商标冲突检索模块相关表结构（MVP）

CREATE TABLE IF NOT EXISTS `trademark_registry` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(200) NOT NULL COMMENT '商标名（原始）',
  `name_norm` VARCHAR(200) NOT NULL COMMENT '规范化商标名（小写/去符号/去空格）',
  `jurisdiction` VARCHAR(50) DEFAULT NULL COMMENT '法域/国家/地区（US/EU/CN/JP等）',
  `nice_class` VARCHAR(50) DEFAULT NULL COMMENT '尼斯分类（可多值，如 25,35）',
  `status` VARCHAR(50) DEFAULT 'active' COMMENT '状态（active/pending/expired/cancelled）',
  `owner` VARCHAR(200) DEFAULT NULL COMMENT '权利人（可选）',
  `registration_no` VARCHAR(100) DEFAULT NULL COMMENT '注册号（可选）',
  `first_use_date` DATE DEFAULT NULL COMMENT '首次使用日期（可选）',
  `source` VARCHAR(50) DEFAULT 'manual' COMMENT '数据来源（manual/import/api）',
  `extra_json` JSON COMMENT '扩展字段',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_tm_norm` (`name_norm`),
  KEY `idx_tm_jurisdiction` (`jurisdiction`),
  KEY `idx_tm_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商标注册库（用于冲突检索）';

