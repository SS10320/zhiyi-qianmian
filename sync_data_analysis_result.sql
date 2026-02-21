-- 在 Docker MySQL 中创建 data_analysis_result 表（如果不存在）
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
