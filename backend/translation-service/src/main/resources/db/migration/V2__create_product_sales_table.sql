-- 商品销售数据表（用于数据分析功能）
-- 用于存储商品的价格、销量、排名、评论等数据，支持趋势分析和 AI 分析

CREATE TABLE IF NOT EXISTS `product_sales` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` VARCHAR(100) NOT NULL COMMENT '商品ID或ASIN',
  `product_name` VARCHAR(500) COMMENT '商品名称',
  `date` DATE NOT NULL COMMENT '数据日期',
  `sales` DECIMAL(10, 2) DEFAULT 0 COMMENT '销售额（元）',
  `quantity` INT DEFAULT 0 COMMENT '销量（件）',
  `price` DECIMAL(10, 2) DEFAULT 0 COMMENT '价格（元）',
  `rank` INT COMMENT '排名',
  `rating` DECIMAL(3, 2) COMMENT '评分（0-5）',
  `review_count` INT DEFAULT 0 COMMENT '评论数',
  `marketplace` VARCHAR(50) DEFAULT 'US' COMMENT '市场/站点（US/UK/DE/JP等）',
  `category` VARCHAR(100) COMMENT '商品类目',
  `platform` VARCHAR(50) DEFAULT 'amazon' COMMENT '平台（amazon/tiktok等）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_date` (`product_id`, `date`, `marketplace`, `platform`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_date` (`date`),
  KEY `idx_marketplace` (`marketplace`),
  KEY `idx_platform` (`platform`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品销售数据表';

-- 商品信息表（存储商品基本信息）
CREATE TABLE IF NOT EXISTS `product_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` VARCHAR(100) NOT NULL COMMENT '商品ID或ASIN',
  `product_name` VARCHAR(500) NOT NULL COMMENT '商品名称',
  `brand` VARCHAR(200) COMMENT '品牌',
  `category` VARCHAR(100) COMMENT '商品类目',
  `marketplace` VARCHAR(50) DEFAULT 'US' COMMENT '市场/站点',
  `platform` VARCHAR(50) DEFAULT 'amazon' COMMENT '平台',
  `description` TEXT COMMENT '商品描述',
  `image_url` VARCHAR(500) COMMENT '商品图片URL',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-在售',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_marketplace` (`product_id`, `marketplace`, `platform`),
  KEY `idx_brand` (`brand`),
  KEY `idx_category` (`category`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- AI 分析结果表（存储 DeepSeek 的分析结果）
CREATE TABLE IF NOT EXISTS `data_analysis_result` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT COMMENT '用户ID',
  `query_id` VARCHAR(100) NOT NULL COMMENT '查询ID（UUID）',
  `query_type` VARCHAR(50) NOT NULL COMMENT '查询类型（trend/summary/anomaly/custom）',
  `analysis_dimension` VARCHAR(50) COMMENT '分析维度（sales/price/rank/reviews）',
  `time_range` VARCHAR(20) COMMENT '时间范围（7d/30d/90d/custom）',
  `start_date` DATE COMMENT '开始日期',
  `end_date` DATE COMMENT '结束日期',
  `insights` TEXT COMMENT '核心洞察',
  `key_findings` JSON COMMENT '关键发现（JSON数组）',
  `recommendations` JSON COMMENT '建议行动（JSON数组）',
  `trend_prediction` TEXT COMMENT '趋势预测',
  `confidence` DECIMAL(3, 2) COMMENT '置信度（0-1）',
  `raw_data` JSON COMMENT '原始数据（JSON格式）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_query_id` (`query_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_query_type` (`query_type`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据分析结果表';
