-- 合规校验模块相关表结构

USE `zhiyi_qianmian`;

-- 合规规则库表（与 translation_schema.sql 里的基础表同名，统一以这里的“完整版字段”为准）
-- 注意：MySQL 不支持 “ALTER TABLE IF EXISTS …” 语法，因此这里先 CREATE（如已存在则跳过），再 ALTER 补齐缺失字段。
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

-- 如表已存在（例如先由 translation_schema.sql 创建了“基础版字段”），则补齐缺失字段（MySQL 8.0+ 支持 ADD COLUMN IF NOT EXISTS）
ALTER TABLE `compliance_rule_library`
  ADD COLUMN IF NOT EXISTS `rule_code` VARCHAR(50) UNIQUE COMMENT '规则编码',
  ADD COLUMN IF NOT EXISTS `severity` VARCHAR(20) DEFAULT 'medium' COMMENT '严重程度（high/medium/low）',
  ADD COLUMN IF NOT EXISTS `description` TEXT COMMENT '规则描述',
  ADD COLUMN IF NOT EXISTS `example_violation` TEXT COMMENT '违规示例',
  ADD COLUMN IF NOT EXISTS `example_compliant` TEXT COMMENT '合规示例',
  ADD COLUMN IF NOT EXISTS `priority` INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）';

-- 合规校验记录表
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

-- 违规案例表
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

-- 插入示例合规规则数据
INSERT INTO `compliance_rule_library` 
(`rule_code`, `target_market`, `category`, `rule_type`, `rule_content`, `replacement_term`, `regulation_source`, `severity`, `description`, `example_violation`, `example_compliant`, `priority`) VALUES
-- 欧盟医疗器械规则
('EU_MDR_001', '欧盟', '医疗器械', 'forbidden_word', '治疗', '辅助改善', 'EU MDR', 'high', 
 '欧盟医疗器械法规禁止使用医疗声明词汇', 
 '本产品可以治疗高血压', 
 '本产品可以辅助改善血压状况', 10),

('EU_MDR_002', '欧盟', '医疗器械', 'forbidden_word', '治愈', '支持健康', 'EU MDR', 'high',
 '禁止使用治愈等绝对性医疗声明',
 '可以治愈疾病',
 '可以支持身体健康', 10),

-- 美国FDA规则
('FDA_FOOD_001', '美国', '食品', 'forbidden_word', '延年益寿', '天然食材，均衡营养补充', 'FDA', 'high',
 'FDA禁止食品使用医疗声明',
 '延年益寿的保健品',
 '天然食材，均衡营养补充', 10),

('FDA_COSMETIC_001', '美国', '美妆个护', 'forbidden_word', '美白祛痘', '温和成分适配敏感肌，改善肌肤暗沉', 'FDA', 'high',
 'FDA对化妆品功效声明有严格限制',
 '美白祛痘产品',
 '温和成分适配敏感肌，改善肌肤暗沉', 10),

-- 日本食品规则
('JP_FOOD_001', '日本', '食品', 'requirement', '原产地标注', '必须标注原产地', '日本食品标签法', 'high',
 '日本食品标签法要求标注原产地',
 NULL,
 '原产地：中国', 8),

-- 欧盟化妆品规则
('EU_CSAR_001', '欧盟', '美妆个护', 'restricted_word', '抗衰老', '需要相关认证', 'EU CSAR', 'medium',
 '抗衰老等功效声明需要提供科学证据',
 '抗衰老精华',
 '建议：需要提供相关认证才能使用此词汇', 7),

-- 美国医疗器械规则
('FDA_MEDICAL_001', '美国', '医疗器械', 'certification', 'FDA认证', '必须通过FDA认证', 'FDA', 'high',
 '医疗器械必须通过FDA认证才能销售',
 'FDA认证的医疗设备',
 '必须通过FDA Class II认证', 10);

-- 插入示例违规案例
INSERT INTO `compliance_violation_case` 
(`rule_id`, `violation_text`, `violation_context`, `suggested_fix`, `status`) VALUES
(1, '治疗', '本产品可以治疗高血压', '建议替换为"辅助改善"', 0),
(3, '延年益寿', '延年益寿的保健品', '建议替换为"天然食材，均衡营养补充"', 0);
