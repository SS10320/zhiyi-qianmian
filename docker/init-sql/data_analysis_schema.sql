-- 数据辅助分析面板相关表结构

USE `zhiyi_qianmian`;

-- 市场数据表
CREATE TABLE IF NOT EXISTS `market_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `category` VARCHAR(100) COMMENT '品类',
  `keyword` VARCHAR(200) COMMENT '关键词',
  `search_volume` INT DEFAULT 0 COMMENT '搜索量',
  `trend` VARCHAR(20) COMMENT '趋势（上升/下降/平稳）',
  `trend_percentage` DECIMAL(5,2) COMMENT '趋势百分比',
  `competition_level` VARCHAR(20) COMMENT '竞争度（高/中/低）',
  `data_date` DATE NOT NULL COMMENT '数据日期',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_market_category` (`market`, `category`),
  KEY `idx_keyword` (`keyword`),
  KEY `idx_data_date` (`data_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='市场数据表';

-- 竞品数据表
CREATE TABLE IF NOT EXISTS `competitor_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `competitor_name` VARCHAR(200) NOT NULL COMMENT '竞品名称',
  `category` VARCHAR(100) NOT NULL COMMENT '品类',
  `platform` VARCHAR(50) COMMENT '平台',
  `market` VARCHAR(50) COMMENT '目标市场',
  `keyword_strategy` JSON COMMENT '关键词策略（JSON格式）',
  `price_min` DECIMAL(10,2) COMMENT '最低价格',
  `price_max` DECIMAL(10,2) COMMENT '最高价格',
  `rating` DECIMAL(3,2) COMMENT '评分',
  `review_count` INT DEFAULT 0 COMMENT '评论数',
  `sales_rank` INT COMMENT '销售排名',
  `battlefield_type` VARCHAR(50) COMMENT '战场类型',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_competitor_category` (`competitor_name`, `category`),
  KEY `idx_platform` (`platform`),
  KEY `idx_market` (`market`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='竞品数据表';

-- 效果数据表
CREATE TABLE IF NOT EXISTS `effect_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '用户ID',
  `brand_id` BIGINT COMMENT '品牌ID',
  `battlefield` VARCHAR(50) COMMENT '战场类型',
  `category` VARCHAR(100) COMMENT '品类',
  `platform` VARCHAR(50) COMMENT '平台',
  `translation_count` INT DEFAULT 0 COMMENT '转译次数',
  `conversion_count` INT DEFAULT 0 COMMENT '转化次数',
  `conversion_rate` DECIMAL(5,4) COMMENT '转化率',
  `satisfaction_score` DECIMAL(3,2) COMMENT '满意度评分',
  `feedback_count` INT DEFAULT 0 COMMENT '反馈次数',
  `data_date` DATE NOT NULL COMMENT '数据日期',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_brand_battlefield` (`brand_id`, `battlefield`),
  KEY `idx_data_date` (`data_date`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='效果数据表';

-- 优化建议表
CREATE TABLE IF NOT EXISTS `optimization_suggestion` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `brand_id` BIGINT COMMENT '品牌ID',
  `suggestion_type` VARCHAR(50) NOT NULL COMMENT '建议类型（market/competitor/effect）',
  `suggestion_category` VARCHAR(100) COMMENT '建议分类',
  `title` VARCHAR(200) NOT NULL COMMENT '建议标题',
  `content` TEXT NOT NULL COMMENT '建议内容',
  `priority` INT DEFAULT 0 COMMENT '优先级（数字越大优先级越高）',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-未读，1-已读，2-已采纳',
  `related_data` JSON COMMENT '相关数据（JSON格式）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `read_at` DATETIME COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_brand` (`user_id`, `brand_id`),
  KEY `idx_type_status` (`suggestion_type`, `status`),
  KEY `idx_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优化建议表';

-- 文化热点表
CREATE TABLE IF NOT EXISTS `cultural_hotspot` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `hotspot_title` VARCHAR(200) NOT NULL COMMENT '热点标题',
  `hotspot_content` TEXT COMMENT '热点内容',
  `hotspot_type` VARCHAR(50) COMMENT '热点类型（时尚/文化/节日等）',
  `related_keywords` VARCHAR(500) COMMENT '相关关键词（逗号分隔）',
  `impact_level` VARCHAR(20) COMMENT '影响级别（高/中/低）',
  `start_date` DATE COMMENT '开始日期',
  `end_date` DATE COMMENT '结束日期',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否有效：0-否，1-是',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_market_active` (`market`, `is_active`),
  KEY `idx_dates` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文化热点表';

-- 插入示例市场数据
INSERT INTO `market_data` (`market`, `category`, `keyword`, `search_volume`, `trend`, `trend_percentage`, `competition_level`, `data_date`) VALUES
('美国', '服装', 'retro Chinese street style', 5000, '上升', 15.5, '中', CURDATE()),
('美国', '服装', 'indie designer', 3000, '上升', 8.2, '低', CURDATE()),
('日本', '服装', '에스테틱 스트릿 웨어', 2000, '平稳', 2.1, '中', CURDATE()),
('美国', '五金工具', 'high-strength alloy', 1500, '下降', -5.3, '高', CURDATE());

-- 插入示例竞品数据
INSERT INTO `competitor_data` (`competitor_name`, `category`, `platform`, `market`, `keyword_strategy`, `price_min`, `price_max`, `rating`, `review_count`, `battlefield_type`) VALUES
('竞品A', '服装', 'Amazon', '美国', '["street style", "urban fashion", "retro"]', 50.00, 100.00, 4.5, 1200, '高感知身份型'),
('竞品B', '五金工具', 'Amazon', '美国', '["industrial grade", "ASTM certified", "heavy duty"]', 30.00, 80.00, 4.3, 800, '专业信任型'),
('竞品C', '家居软装', 'Amazon', '日本', '["small space", "minimalist", "storage"]', 20.00, 60.00, 4.6, 1500, '场景生活型');

-- 插入示例文化热点
INSERT INTO `cultural_hotspot` (`market`, `hotspot_title`, `hotspot_content`, `hotspot_type`, `related_keywords`, `impact_level`, `start_date`, `end_date`) VALUES
('美国', 'Y2K Fashion Revival', 'Y2K时尚风格复兴，千禧年风格重新流行', '时尚', 'Y2K,fashion,retro,millennial', '高', DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 30 DAY)),
('日本', '极简收纳趋势', '日式极简收纳风格持续流行', '生活方式', 'minimalist,storage,organization,Japanese style', '中', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 60 DAY));
