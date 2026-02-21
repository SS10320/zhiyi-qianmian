-- From docker/init-sql/metadata_schema.sql (USE removed for Flyway)
-- 元数据驱动（3.1）相关表结构

CREATE TABLE IF NOT EXISTS `meta_namespace` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` VARCHAR(64) NOT NULL COMMENT '命名空间编码（唯一）',
  `name` VARCHAR(128) NOT NULL COMMENT '命名空间名称',
  `description` TEXT COMMENT '描述',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_namespace_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据命名空间';

CREATE TABLE IF NOT EXISTS `meta_field_def` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `namespace_code` VARCHAR(64) NOT NULL COMMENT '命名空间编码',
  `field_code` VARCHAR(64) NOT NULL COMMENT '字段编码（唯一/可复用）',
  `field_name` VARCHAR(128) NOT NULL COMMENT '字段名称（中文）',
  `field_type` VARCHAR(32) NOT NULL COMMENT '字段类型（string/int/decimal/bool/date/datetime/json/enum/array）',
  `description` TEXT COMMENT '字段说明',
  `is_required_default` TINYINT DEFAULT 0 COMMENT '默认是否必填：0-否，1-是',
  `default_value` VARCHAR(500) COMMENT '默认值（字符串/JSON）',
  `validation_json` JSON COMMENT '校验规则（JSON Schema片段/正则/范围等）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_field_def` (`namespace_code`, `field_code`),
  KEY `idx_meta_field_type` (`field_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据字段定义（字段字典）';

CREATE TABLE IF NOT EXISTS `meta_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `namespace_code` VARCHAR(64) NOT NULL COMMENT '命名空间编码',
  `category_code` VARCHAR(64) NOT NULL COMMENT '品类编码（唯一）',
  `category_name` VARCHAR(128) NOT NULL COMMENT '品类名称',
  `description` TEXT COMMENT '品类描述',
  `battlefield_type` VARCHAR(50) COMMENT '推荐战场类型（高感知身份型/专业信任型/场景生活型/合规敏感型）',
  `tags` VARCHAR(500) COMMENT '标签（逗号分隔）',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_category` (`namespace_code`, `category_code`),
  KEY `idx_meta_category_battlefield` (`battlefield_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据品类定义';

CREATE TABLE IF NOT EXISTS `meta_market` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `namespace_code` VARCHAR(64) NOT NULL COMMENT '命名空间编码',
  `market_code` VARCHAR(64) NOT NULL COMMENT '市场编码（US/JP/EU/SEA等）',
  `market_name` VARCHAR(128) NOT NULL COMMENT '市场名称（中文）',
  `language` VARCHAR(16) NOT NULL COMMENT '语言（en/ja/de等）',
  `currency` VARCHAR(16) COMMENT '货币（USD/JPY/EUR等）',
  `date_format` VARCHAR(32) COMMENT '日期格式（如MM/DD/YYYY）',
  `number_format` VARCHAR(32) COMMENT '数字格式（如1,234.56）',
  `locale_json` JSON COMMENT '本地化信息（单位、时区、节日等）',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_market` (`namespace_code`, `market_code`),
  KEY `idx_meta_market_language` (`language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据市场定义';

CREATE TABLE IF NOT EXISTS `meta_category_field` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `namespace_code` VARCHAR(64) NOT NULL COMMENT '命名空间编码',
  `category_code` VARCHAR(64) NOT NULL COMMENT '品类编码',
  `field_code` VARCHAR(64) NOT NULL COMMENT '字段编码',
  `is_enabled` TINYINT DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `is_required` TINYINT DEFAULT 0 COMMENT '是否必填：0-否，1-是',
  `display_order` INT DEFAULT 0 COMMENT '展示顺序',
  `ui_schema_json` JSON COMMENT 'UI配置（控件类型、placeholder、help等）',
  `rule_json` JSON COMMENT '字段规则（覆盖字段字典validation_json）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_category_field` (`namespace_code`, `category_code`, `field_code`),
  KEY `idx_meta_category_field_order` (`category_code`, `display_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据品类字段配置';

CREATE TABLE IF NOT EXISTS `meta_market_field` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `namespace_code` VARCHAR(64) NOT NULL COMMENT '命名空间编码',
  `market_code` VARCHAR(64) NOT NULL COMMENT '市场编码',
  `field_code` VARCHAR(64) NOT NULL COMMENT '字段编码',
  `field_name_local` VARCHAR(128) COMMENT '字段本地化名称',
  `unit` VARCHAR(32) COMMENT '单位（cm/inch等）',
  `format` VARCHAR(64) COMMENT '格式（currency/percent等）',
  `enum_mapping_json` JSON COMMENT '枚举映射（如国标->美标尺码）',
  `rule_json` JSON COMMENT '字段规则（市场侧覆盖）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_market_field` (`namespace_code`, `market_code`, `field_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据市场字段配置';

CREATE TABLE IF NOT EXISTS `meta_adaptation_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `namespace_code` VARCHAR(64) NOT NULL COMMENT '命名空间编码',
  `rule_code` VARCHAR(64) NOT NULL COMMENT '规则编码（唯一）',
  `source_category` VARCHAR(64) NOT NULL COMMENT '源品类',
  `source_market` VARCHAR(64) NOT NULL COMMENT '源市场',
  `target_category` VARCHAR(64) NOT NULL COMMENT '目标品类',
  `target_market` VARCHAR(64) NOT NULL COMMENT '目标市场',
  `field_mappings_json` JSON NOT NULL COMMENT '字段映射与转换规则（JSON）',
  `translation_rules_json` JSON COMMENT '转译策略参数（战场/风格微调等）',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：0-否，1-是',
  `priority` INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meta_adaptation_rule` (`namespace_code`, `rule_code`),
  KEY `idx_meta_adaptation_match` (`namespace_code`, `source_category`, `source_market`, `target_category`, `target_market`, `is_active`),
  KEY `idx_meta_adaptation_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='元数据适配规则（多品类/多市场动态适配）';

