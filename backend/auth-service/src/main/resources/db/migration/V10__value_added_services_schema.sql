-- From docker/init-sql/value_added_services_schema.sql (USE removed for Flyway)
-- 增值服务模块

CREATE TABLE IF NOT EXISTS `value_added_service` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `service_code` VARCHAR(50) NOT NULL COMMENT '服务编码（trademark_screening/industry_pack/insight_report）',
  `service_name` VARCHAR(100) NOT NULL COMMENT '服务名称',
  `service_type` VARCHAR(50) NOT NULL COMMENT '服务类型（one_off/pack/report）',
  `price_cents` BIGINT NOT NULL DEFAULT 0 COMMENT '价格（分）',
  `currency` VARCHAR(10) NOT NULL DEFAULT 'CNY',
  `description` TEXT COMMENT '描述',
  `deliver_sla_hours` INT DEFAULT 24 COMMENT '交付SLA（小时）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `config_json` JSON COMMENT '服务配置（行业包包含项/报告模板等）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_service_code` (`service_code`),
  KEY `idx_service_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='增值服务商品目录';

CREATE TABLE IF NOT EXISTS `value_added_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL,
  `brand_id` BIGINT DEFAULT NULL,
  `service_code` VARCHAR(50) NOT NULL,
  `quantity` INT DEFAULT 1,
  `amount_cents` BIGINT NOT NULL DEFAULT 0,
  `currency` VARCHAR(10) NOT NULL DEFAULT 'CNY',
  `status` VARCHAR(20) NOT NULL DEFAULT 'created' COMMENT 'created/paid/processing/delivered/cancelled/failed',
  `request_payload_json` JSON COMMENT '用户提交的服务请求（如商标名/法域/行业包选择等）',
  `paid_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_order_user` (`user_id`, `created_at`),
  KEY `idx_order_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='增值服务订单';

CREATE TABLE IF NOT EXISTS `value_added_delivery` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/running/success/failed',
  `result_payload_json` JSON COMMENT '交付结果（如商标命中/行业包开通结果/报告摘要与下载信息等）',
  `error_message` VARCHAR(500) DEFAULT NULL,
  `started_at` DATETIME DEFAULT NULL,
  `finished_at` DATETIME DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_delivery_order` (`order_no`),
  KEY `idx_delivery_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='增值服务交付记录';

