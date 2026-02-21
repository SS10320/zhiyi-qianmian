-- 创建数据库
CREATE DATABASE IF NOT EXISTS `zhiyi_qianmian` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建Nacos配置数据库
CREATE DATABASE IF NOT EXISTS `nacos_config` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `zhiyi_qianmian`;

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名（可选）',
  `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号（登录账号）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `agreed_terms` TINYINT DEFAULT 0 COMMENT '是否同意用户协议：0-未同意，1-已同意',
  `agreed_privacy` TINYINT DEFAULT 0 COMMENT '是否同意隐私政策：0-未同意，1-已同意',
  `agreed_time` DATETIME DEFAULT NULL COMMENT '同意时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 品牌表
CREATE TABLE IF NOT EXISTS `brand` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `name` VARCHAR(100) NOT NULL COMMENT '品牌名称',
  `style` VARCHAR(50) DEFAULT NULL COMMENT '品牌风格',
  `description` TEXT DEFAULT NULL COMMENT '品牌描述',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- 转译记录表
CREATE TABLE IF NOT EXISTS `translation_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `brand_id` BIGINT DEFAULT NULL COMMENT '品牌ID',
  `source_text` TEXT NOT NULL COMMENT '原始文本',
  `translated_text` TEXT DEFAULT NULL COMMENT '转译文本',
  `source_lang` VARCHAR(10) NOT NULL COMMENT '源语言',
  `target_lang` VARCHAR(10) NOT NULL COMMENT '目标语言',
  `status` TINYINT DEFAULT 0 COMMENT '状态：0-处理中，1-成功，2-失败',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_brand_id` (`brand_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='转译记录表';
