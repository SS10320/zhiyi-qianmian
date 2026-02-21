-- 元数据驱动（3.1）相关表结构
-- 目标：通过“配置（元数据）”支持多品类/多市场动态适配，而不是写死字段
-- 说明：本脚本可与现有 init.sql / brand_schema.sql / translation_schema.sql / data_analysis_schema.sql 一起执行

USE `zhiyi_qianmian`;

-- 1) 元数据命名空间（可选，用于隔离不同模块/租户/环境）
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

-- 2) 字段定义（全局字段字典）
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

-- 3) 品类定义（Category）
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

-- 4) 市场定义（Market）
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

-- 5) 品类字段配置（字段在该品类下的启用/必填/顺序/提示等）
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

-- 6) 市场字段配置（字段在该市场下的名称、单位、格式、枚举映射等）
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

-- 7) 适配规则（Category/Market -> Category/Market 的字段映射与转换）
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

-- ===== 示例数据（最小可用）=====
INSERT IGNORE INTO `meta_namespace` (`code`, `name`, `description`) VALUES
('default', '默认命名空间', '默认租户/环境使用');

-- 字段字典：示例字段
INSERT IGNORE INTO `meta_field_def`
(`namespace_code`, `field_code`, `field_name`, `field_type`, `description`, `is_required_default`, `validation_json`)
VALUES
('default', 'title', '标题', 'string', '商品标题/Listing Title', 1, '{\"maxLength\":200}'),
('default', 'bullet_points', '五点描述', 'array', '要点列表', 0, '{\"maxItems\":5}'),
('default', 'description', '详情描述', 'string', '商品详情描述', 0, '{\"maxLength\":2000}'),
('default', 'size', '尺码', 'enum', '服装尺码', 0, '{\"enum\":[\"XS\",\"S\",\"M\",\"L\",\"XL\"]}'),
('default', 'material', '材质', 'string', '材质/面料', 0, NULL),
('default', 'price', '价格', 'decimal', '价格', 0, '{\"minimum\":0}'),
('default', 'origin', '原产地', 'string', '原产地标注（食品等）', 0, NULL);

-- 品类：服装 & 食品
INSERT IGNORE INTO `meta_category`
(`namespace_code`, `category_code`, `category_name`, `description`, `battlefield_type`, `tags`)
VALUES
('default', 'CLOTHING', '服装', '服饰类目（潮流/国潮/街头风等）', '高感知身份型', '服装,潮流,Z世代'),
('default', 'FOOD', '食品', '食品类目（合规敏感）', '合规敏感型', '食品,高风险,合规');

-- 市场：美国/日本/欧盟
INSERT IGNORE INTO `meta_market`
(`namespace_code`, `market_code`, `market_name`, `language`, `currency`, `date_format`, `number_format`, `locale_json`)
VALUES
('default', 'US', '美国', 'en', 'USD', 'MM/DD/YYYY', '1,234.56', '{\"unitSystem\":\"imperial\",\"timezone\":\"America/Los_Angeles\"}'),
('default', 'JP', '日本', 'ja', 'JPY', 'YYYY/MM/DD', '1,234', '{\"unitSystem\":\"metric\",\"timezone\":\"Asia/Tokyo\"}'),
('default', 'EU', '欧盟', 'en', 'EUR', 'DD/MM/YYYY', '1.234,56', '{\"unitSystem\":\"metric\",\"timezone\":\"Europe/Berlin\"}');

-- 品类字段：服装启用size/material；食品启用origin
INSERT IGNORE INTO `meta_category_field`
(`namespace_code`, `category_code`, `field_code`, `is_enabled`, `is_required`, `display_order`, `ui_schema_json`)
VALUES
('default', 'CLOTHING', 'title', 1, 1, 1, '{\"widget\":\"input\",\"placeholder\":\"输入商品标题\"}'),
('default', 'CLOTHING', 'size', 1, 0, 10, '{\"widget\":\"select\"}'),
('default', 'CLOTHING', 'material', 1, 0, 20, '{\"widget\":\"input\"}'),
('default', 'CLOTHING', 'bullet_points', 1, 0, 30, '{\"widget\":\"textarea\"}'),
('default', 'FOOD', 'title', 1, 1, 1, '{\"widget\":\"input\"}'),
('default', 'FOOD', 'origin', 1, 1, 10, '{\"widget\":\"input\",\"placeholder\":\"例如：中国\"}');

-- 市场字段：US价格货币USD；JP价格货币JPY，字段名本地化
INSERT IGNORE INTO `meta_market_field`
(`namespace_code`, `market_code`, `field_code`, `field_name_local`, `unit`, `format`, `enum_mapping_json`)
VALUES
('default', 'US', 'price', 'Price', NULL, 'currency', '{\"currency\":\"USD\"}'),
('default', 'JP', 'price', '価格', NULL, 'currency', '{\"currency\":\"JPY\"}'),
('default', 'EU', 'price', 'Price', NULL, 'currency', '{\"currency\":\"EUR\"}'),
('default', 'US', 'size', 'Size', NULL, NULL, NULL),
('default', 'JP', 'size', 'サイズ', NULL, NULL, NULL);

-- 适配规则：服装 US -> JP（示例：price汇率换算/字段直映射）
INSERT IGNORE INTO `meta_adaptation_rule`
(`namespace_code`, `rule_code`, `source_category`, `source_market`, `target_category`, `target_market`, `field_mappings_json`, `translation_rules_json`, `priority`)
VALUES
('default', 'CLOTHING_US_TO_JP', 'CLOTHING', 'US', 'CLOTHING', 'JP',
 '[
   {\"sourceField\":\"size\",\"targetField\":\"size\",\"transformation\":\"direct\"},
   {\"sourceField\":\"price\",\"targetField\":\"price\",\"transformation\":\"currency_conversion\",\"params\":{\"from\":\"USD\",\"to\":\"JPY\",\"rate\":150}},
   {\"sourceField\":\"title\",\"targetField\":\"title\",\"transformation\":\"direct\"}
 ]',
 '{\"battlefield\":\"高感知身份型\",\"styleAdjustment\":\"日式简约风格\"}',
 10);

