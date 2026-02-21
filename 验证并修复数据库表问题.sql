-- 验证并修复 brand_registration 表问题 (Verify and Fix brand_registration Table Issue)
-- 请在 MySQL (端口 3307) 中执行此脚本

-- 1. 确认当前数据库
SELECT DATABASE() AS current_database;

-- 2. 切换到正确的数据库
USE zhiyi_qianmian;

-- 3. 检查表是否存在
SHOW TABLES LIKE 'brand_registration';

-- 4. 如果表不存在，创建表
CREATE TABLE IF NOT EXISTS `brand_registration` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `brand_id` BIGINT DEFAULT NULL COMMENT '关联的品牌ID（如果创建了品牌）',
  `target_market` VARCHAR(50) NOT NULL COMMENT '目标市场',
  `platforms` JSON NOT NULL COMMENT '电商平台列表（JSON数组）',
  `store_name` VARCHAR(200) NOT NULL COMMENT '店铺名称',
  `brand_name` VARCHAR(100) DEFAULT NULL COMMENT '品牌名称',
  `main_category` VARCHAR(100) NOT NULL COMMENT '主营类目',
  `sku_name` VARCHAR(200) NOT NULL COMMENT '代表性SKU名称',
  `selling_points` JSON NOT NULL COMMENT '核心卖点列表（JSON数组）',
  `materials` TEXT DEFAULT NULL COMMENT '材质/参数/认证',
  `operation_goal` VARCHAR(200) NOT NULL COMMENT '运营目标',
  `amazon_info` JSON DEFAULT NULL COMMENT 'Amazon平台信息（JSON对象）',
  `tiktok_info` JSON DEFAULT NULL COMMENT 'TikTok Shop平台信息（JSON对象）',
  `battlefield` VARCHAR(50) DEFAULT NULL COMMENT 'AI判断的战场类型',
  `battlefield_label` VARCHAR(100) DEFAULT NULL COMMENT '战场类型中文名称',
  `confidence` DECIMAL(3,2) DEFAULT NULL COMMENT 'AI判断置信度',
  `reasoning` TEXT DEFAULT NULL COMMENT 'AI判定依据',
  `strategies` JSON DEFAULT NULL COMMENT '系统启用的生成策略列表（JSON数组）',
  `compliance_tips` TEXT DEFAULT NULL COMMENT '合规提示',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-已提交，2-已确认',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_brand_id` (`brand_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌登记表';

-- 5. 验证表结构
DESC brand_registration;

-- 6. 验证表在正确的数据库中
SELECT 
    TABLE_SCHEMA,
    TABLE_NAME,
    TABLE_TYPE
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'zhiyi_qianmian' 
AND TABLE_NAME = 'brand_registration';

-- 7. 测试插入（可选，测试用）
-- INSERT INTO brand_registration 
-- (user_id, target_market, platforms, store_name, main_category, sku_name, selling_points, operation_goal, status) 
-- VALUES 
-- (1, 'US', '["Amazon"]', '测试店铺', 'apparel_footwear', '测试SKU', '["卖点1"]', 'quick_launch', 1);
