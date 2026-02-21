-- 第五板块：迭代反馈机制（功能灰度发布 + 用户反馈收集）

USE `zhiyi_qianmian`;

-- 1) 功能开关 & 灰度策略
CREATE TABLE IF NOT EXISTS `feature_flag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `flag_key` VARCHAR(100) NOT NULL COMMENT '开关键，如 translation.new_engine',
  `flag_name` VARCHAR(200) NOT NULL,
  `enabled` TINYINT DEFAULT 0 COMMENT '全量开关：0-关 1-开',
  `strategy_type` VARCHAR(50) DEFAULT 'all' COMMENT 'all/percent/user_list',
  `percent` INT DEFAULT NULL COMMENT '百分比灰度，如 10 表示 10%',
  `user_list` TEXT COMMENT '指定用户ID列表，逗号分隔（MVP）',
  `config_json` JSON COMMENT '扩展配置，如按 org 维度、按渠道等',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_flag_key` (`flag_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='功能开关 / 灰度发布策略';

-- 2) 实验分组（可选，用于AB测试；MVP 先保留结构）
CREATE TABLE IF NOT EXISTS `experiment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `exp_key` VARCHAR(100) NOT NULL,
  `exp_name` VARCHAR(200) NOT NULL,
  `status` VARCHAR(20) DEFAULT 'active',
  `config_json` JSON,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exp_key` (`exp_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验定义';

CREATE TABLE IF NOT EXISTS `experiment_assignment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `exp_key` VARCHAR(100) NOT NULL,
  `user_id` BIGINT DEFAULT NULL,
  `org_id` BIGINT DEFAULT NULL,
  `bucket` VARCHAR(50) NOT NULL COMMENT 'A/B/C等',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_exp_user` (`exp_key`, `user_id`),
  KEY `idx_exp_org` (`exp_key`, `org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验分组记录';

-- 3) 用户反馈
CREATE TABLE IF NOT EXISTS `user_feedback` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT DEFAULT NULL,
  `org_id` BIGINT DEFAULT NULL,
  `feature_key` VARCHAR(100) DEFAULT NULL COMMENT '关联功能或模块，如 translation.engine',
  `scene` VARCHAR(100) DEFAULT NULL COMMENT '使用场景标签，如 translation/detail',
  `rating` TINYINT DEFAULT NULL COMMENT '评分 1-5',
  `feedback_type` VARCHAR(50) DEFAULT 'general' COMMENT 'general/bug/idea',
  `content` TEXT NOT NULL COMMENT '反馈内容',
  `meta_json` JSON COMMENT '额外信息（浏览器/语言/数据ID等，避免存个人隐私）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_feedback_user` (`user_id`),
  KEY `idx_feedback_feature` (`feature_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈';

