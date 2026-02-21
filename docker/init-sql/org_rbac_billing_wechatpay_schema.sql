-- 第四模块（扩展）：多账号协同（组织/权限）+ 计费（组织级）+ 微信支付（订单/回调）

USE `zhiyi_qianmian`;

-- 1) 组织（团队）
CREATE TABLE IF NOT EXISTS `org` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `org_name` VARCHAR(100) NOT NULL,
  `owner_user_id` BIGINT NOT NULL,
  `status` TINYINT DEFAULT 1 COMMENT '0-禁用，1-启用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_org_owner` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织/团队';

CREATE TABLE IF NOT EXISTS `org_member` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `org_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `member_status` VARCHAR(20) DEFAULT 'active' COMMENT 'active/invited/disabled',
  `invite_email` VARCHAR(100) DEFAULT NULL,
  `invite_token` VARCHAR(64) DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_user` (`org_id`, `user_id`),
  KEY `idx_member_org` (`org_id`),
  KEY `idx_member_invite_token` (`invite_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织成员/邀请';

-- 2) RBAC：角色/权限/绑定
CREATE TABLE IF NOT EXISTS `rbac_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `org_id` BIGINT NOT NULL,
  `role_code` VARCHAR(50) NOT NULL COMMENT 'owner/admin/member/viewer',
  `role_name` VARCHAR(100) NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_role` (`org_id`, `role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RBAC 角色（组织内）';

CREATE TABLE IF NOT EXISTS `rbac_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `perm_key` VARCHAR(100) NOT NULL COMMENT '如 brand.read / brand.write / billing.manage',
  `perm_name` VARCHAR(200) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_perm_key` (`perm_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限字典（全局）';

CREATE TABLE IF NOT EXISTS `rbac_role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `role_id` BIGINT NOT NULL,
  `perm_key` VARCHAR(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_perm` (`role_id`, `perm_key`),
  KEY `idx_rp_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限';

CREATE TABLE IF NOT EXISTS `rbac_member_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `org_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `role_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_role` (`org_id`, `user_id`, `role_id`),
  KEY `idx_mr_org_user` (`org_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成员-角色';

-- 3) 组织级订阅与用量（从 userId 升级到 orgId）
CREATE TABLE IF NOT EXISTS `org_subscription` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `org_id` BIGINT NOT NULL,
  `plan_code` VARCHAR(50) NOT NULL,
  `status` VARCHAR(20) DEFAULT 'active' COMMENT 'active/expired/cancelled',
  `start_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `end_at` DATETIME DEFAULT NULL,
  `auto_renew` TINYINT DEFAULT 0,
  `extra_json` JSON,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_active` (`org_id`, `status`),
  KEY `idx_org_plan` (`org_id`, `plan_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织订阅';

CREATE TABLE IF NOT EXISTS `org_quota_usage` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `org_id` BIGINT NOT NULL,
  `quota_key` VARCHAR(100) NOT NULL,
  `period` VARCHAR(20) DEFAULT 'monthly',
  `period_start` DATE NOT NULL,
  `period_end` DATE NOT NULL,
  `used` BIGINT DEFAULT 0,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_org_quota_period` (`org_id`, `quota_key`, `period_start`, `period_end`),
  KEY `idx_org_quota` (`org_id`, `quota_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织配额使用统计';

-- 4) 计费订单（支付渠道抽象）+ 微信支付交易表
CREATE TABLE IF NOT EXISTS `billing_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL,
  `org_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL COMMENT '下单人',
  `biz_type` VARCHAR(50) NOT NULL COMMENT 'subscription/value_added',
  `biz_ref` VARCHAR(64) DEFAULT NULL COMMENT '业务引用（如 plan_code 或增值服务 order_no）',
  `amount_cents` BIGINT NOT NULL,
  `currency` VARCHAR(10) NOT NULL DEFAULT 'CNY',
  `channel` VARCHAR(20) NOT NULL DEFAULT 'wechatpay',
  `status` VARCHAR(20) NOT NULL DEFAULT 'created' COMMENT 'created/paid/closed/failed',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `paid_at` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_billing_order_no` (`order_no`),
  KEY `idx_billing_org` (`org_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费订单';

CREATE TABLE IF NOT EXISTS `wechatpay_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `out_trade_no` VARCHAR(64) NOT NULL COMMENT '商户订单号（billing_order.order_no）',
  `transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '微信支付订单号',
  `trade_state` VARCHAR(32) DEFAULT NULL COMMENT 'SUCCESS/NOTPAY/CLOSED/REFUND...',
  `payer_openid` VARCHAR(64) DEFAULT NULL,
  `amount_total` BIGINT DEFAULT NULL,
  `notify_raw_json` JSON COMMENT '回调原文（已解密）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wechat_out_trade_no` (`out_trade_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信支付交易记录';

-- 5) RBAC 权限字典种子（可继续扩展）
INSERT INTO `rbac_permission` (`perm_key`, `perm_name`) VALUES
('org.manage','组织管理'),
('member.invite','成员邀请'),
('member.manage','成员管理'),
('billing.manage','计费管理'),
('brand.read','品牌查看'),
('brand.write','品牌编辑'),
('translation.use','转译使用'),
('analytics.view','分析查看')
ON DUPLICATE KEY UPDATE perm_name=VALUES(perm_name);

