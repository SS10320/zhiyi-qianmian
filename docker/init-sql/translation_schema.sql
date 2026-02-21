-- 智能文化转译引擎相关表结构

USE `zhiyi_qianmian`;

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

-- 插入战场分类映射数据
INSERT INTO `battlefield_category_mapping` (`category`, `battlefield_type`, `priority`, `description`) VALUES
-- 高感知身份型战场
('原创设计服装', '高感知身份型', 10, '国潮服饰、街头风等'),
('潮流美妆', '高感知身份型', 10, '小众彩妆、圈层专属妆效'),
('个性配饰', '高感知身份型', 10, '原创首饰、潮牌箱包'),
('文化IP衍生品', '高感知身份型', 10, 'IP周边产品'),

-- 专业信任型战场
('五金工具', '专业信任型', 10, '工业级扳手、精密测量仪器'),
('医疗器械', '专业信任型', 10, '家用医疗监测设备、医用耗材'),
('汽车配件', '专业信任型', 10, '原厂级维修配件、改装零件'),
('工业耗材', '专业信任型', 10, '耐高温密封件、精密轴承'),
('实验室设备', '专业信任型', 10, '小型检测仪器、实验耗材'),

-- 场景生活型战场
('家居软装', '场景生活型', 10, '收纳用品、窗帘灯具、装饰摆件'),
('厨房家电', '场景生活型', 10, '小型料理机、空气炸锅、节水厨具'),
('消费电子', '场景生活型', 10, '便携投影仪、智能家居设备、小型风扇'),
('户外用品', '场景生活型', 10, '露营装备、野餐套装、运动配件'),

-- 合规敏感型战场
('食品', '合规敏感型', 10, '各类食品、保健品'),
('母婴用品', '合规敏感型', 10, '婴儿用品、儿童玩具'),
('美妆个护', '合规敏感型', 8, '化妆品、护肤品（部分场景）'),
('保健品', '合规敏感型', 10, '营养补充品');

-- 插入示例亚文化语义数据
INSERT INTO `subculture_semantic_library` (`source_term`, `target_market`, `subculture_type`, `translated_term`, `usage_scenario`) VALUES
('国潮', '美国', '街头文化', 'retro Chinese street style', '服装、配饰'),
('国潮', '韩国', '美学圈层', '에스테틱 스트릿 웨어', '服装、配饰'),
('小众设计', '美国', '独立设计师', 'independent designer piece, exclusive aesthetic', '服装、配饰、美妆'),
('环保面料', '美国', '可持续时尚', 'sustainable activewear with recycled fabric', '服装'),
('圈层专属', '美国', '亚文化', 'exclusive aesthetic circle', '美妆、配饰');

-- 插入示例专业术语数据
INSERT INTO `professional_term_library` (`source_term`, `industry_field`, `target_market`, `standard_translation`, `industry_standard`) VALUES
('高强度合金', '五金工具', '美国', 'high-strength alloy compliant with ASTM A36 standard', 'ASTM A36'),
('安全无毒', '医疗器械', '美国', 'FDA certified, non-toxic medical grade material', 'FDA'),
('精度等级0.01mm', '精密测量', '德国', 'precision grade 0.01mm, DIN standard compliant', 'DIN'),
('原厂适配', '汽车配件', '日本', 'OEM compatible, JIS auto parts standard compliant', 'JIS');

-- 插入示例地域化场景数据
INSERT INTO `regional_scene_library` (`scene_type`, `target_market`, `scene_description`, `applicable_category`, `emotion_keywords`) VALUES
('小户型收纳', '日本', '日式小户型橱柜专属收纳盒，分层设计节省80%空间，适配和风家居风格', '家居软装', '简约、实用、空间优化'),
('热带气候适配', '东南亚', '热带高温适配，静音设计适合卧室/租房使用，USB充电便携移动', '消费电子', '便捷、舒适、实用'),
('家庭露营', '美国', '家庭野餐/露营必备，折叠设计便于车载，承重适配4人家庭使用', '户外用品', '温馨、便捷、家庭时光'),
('开放式厨房', '欧洲', '适配欧洲开放式厨房设计，静音运行不打扰家庭聚会', '厨房家电', '温馨、便捷、家庭氛围');

-- 插入示例合规规则数据
INSERT INTO `compliance_rule_library` (`target_market`, `category`, `rule_type`, `rule_content`, `replacement_term`, `regulation_source`) VALUES
('欧盟', '医疗器械', 'forbidden_word', '治疗', '辅助改善', 'EU MDR'),
('欧盟', '医疗器械', 'forbidden_word', '治愈', '支持健康', 'EU MDR'),
('美国', '美妆个护', 'forbidden_word', '美白祛痘', '温和成分适配敏感肌，改善肌肤暗沉', 'FDA'),
('美国', '食品', 'forbidden_word', '延年益寿', '天然食材，均衡营养补充', 'FDA'),
('日本', '食品', 'requirement', '食品标签法', '必须标注原产地、成分、保质期', '日本食品标签法');
