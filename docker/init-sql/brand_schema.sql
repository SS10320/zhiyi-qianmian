-- 品牌风格中枢相关表结构

USE `zhiyi_qianmian`;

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

-- 插入默认风格模板
INSERT INTO `brand_style_template` (`template_name`, `style_type`, `industry`, `template_json`, `description`, `is_system`) VALUES
('专业信任型-通用', '专业信任型', '通用', 
'{"styleProfile":{"styleType":"专业信任型","tone":{"formality":"正式","warmth":"中性","energy":"中等活力"},"personality":["专业","可靠","权威"],"keywords":["专业","可靠","权威","认证","标准"]},"translationRules":{"sentenceLength":"中等","punctuationStyle":"标准"}}',
'专业信任型风格模板，适用于B2B、工业品等', 1),

('高感知身份型-通用', '高感知身份型', '通用',
'{"styleProfile":{"styleType":"高感知身份型","tone":{"formality":"正式","warmth":"中性","energy":"低活力"},"personality":["精致","高端","优雅"],"keywords":["尊贵","独特","精致","品味","身份"]},"translationRules":{"sentenceLength":"长句","punctuationStyle":"丰富"}}',
'高感知身份型风格模板，适用于奢侈品、高端品牌', 1),

('情感共鸣型-通用', '情感共鸣型', '通用',
'{"styleProfile":{"styleType":"情感共鸣型","tone":{"formality":"半正式","warmth":"温暖","energy":"高活力"},"personality":["温暖","亲切","人性化"],"keywords":["情感","故事","温暖","共鸣","人性"]},"translationRules":{"sentenceLength":"中等","punctuationStyle":"标准"}}',
'情感共鸣型风格模板，适用于快消品、生活方式品牌', 1),

('性价比导向型-通用', '性价比导向型', '通用',
'{"styleProfile":{"styleType":"性价比导向型","tone":{"formality":"半正式","warmth":"中性","energy":"中等活力"},"personality":["实用","可靠","实惠"],"keywords":["实惠","性价比","实用","优惠","价值"]},"translationRules":{"sentenceLength":"短句","punctuationStyle":"简洁"}}',
'性价比导向型风格模板，适用于大众消费品、电商平台', 1),

('创新科技型-通用', '创新科技型', '通用',
'{"styleProfile":{"styleType":"创新科技型","tone":{"formality":"半正式","warmth":"中性","energy":"高活力"},"personality":["创新","科技","前沿"],"keywords":["创新","科技","智能","前沿","未来"]},"translationRules":{"sentenceLength":"中等","punctuationStyle":"标准"}}',
'创新科技型风格模板，适用于科技产品、智能设备', 1);
