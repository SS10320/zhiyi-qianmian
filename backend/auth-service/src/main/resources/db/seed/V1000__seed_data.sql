-- Optional seed data (enabled only when Flyway locations include classpath:db/seed)

-- 战场分类映射（避免重复插入：表有唯一键 uk_category_battlefield）
INSERT IGNORE INTO `battlefield_category_mapping` (`category`, `battlefield_type`, `priority`, `description`) VALUES
('原创设计服装', '高感知身份型', 10, '国潮服饰、街头风等'),
('潮流美妆', '高感知身份型', 10, '小众彩妆、圈层专属妆效'),
('个性配饰', '高感知身份型', 10, '原创首饰、潮牌箱包'),
('文化IP衍生品', '高感知身份型', 10, 'IP周边产品'),
('五金工具', '专业信任型', 10, '工业级扳手、精密测量仪器'),
('医疗器械', '专业信任型', 10, '家用医疗监测设备、医用耗材'),
('汽车配件', '专业信任型', 10, '原厂级维修配件、改装零件'),
('工业耗材', '专业信任型', 10, '耐高温密封件、精密轴承'),
('实验室设备', '专业信任型', 10, '小型检测仪器、实验耗材'),
('家居软装', '场景生活型', 10, '收纳用品、窗帘灯具、装饰摆件'),
('厨房家电', '场景生活型', 10, '小型料理机、空气炸锅、节水厨具'),
('消费电子', '场景生活型', 10, '便携投影仪、智能家居设备、小型风扇'),
('户外用品', '场景生活型', 10, '露营装备、野餐套装、运动配件'),
('食品', '合规敏感型', 10, '各类食品、保健品'),
('母婴用品', '合规敏感型', 10, '婴儿用品、儿童玩具'),
('美妆个护', '合规敏感型', 8, '化妆品、护肤品（部分场景）'),
('保健品', '合规敏感型', 10, '营养补充品');

-- 示例亚文化语义数据
INSERT INTO `subculture_semantic_library` (`source_term`, `target_market`, `subculture_type`, `translated_term`, `usage_scenario`) VALUES
('国潮', '美国', '街头文化', 'retro Chinese street style', '服装、配饰'),
('国潮', '韩国', '美学圈层', '에스테틱 스트릿 웨어', '服装、配饰'),
('小众设计', '美国', '独立设计师', 'independent designer piece, exclusive aesthetic', '服装、配饰、美妆'),
('环保面料', '美国', '可持续时尚', 'sustainable activewear with recycled fabric', '服装'),
('圈层专属', '美国', '亚文化', 'exclusive aesthetic circle', '美妆、配饰');

-- 示例专业术语数据
INSERT INTO `professional_term_library` (`source_term`, `industry_field`, `target_market`, `standard_translation`, `industry_standard`) VALUES
('高强度合金', '五金工具', '美国', 'high-strength alloy compliant with ASTM A36 standard', 'ASTM A36'),
('安全无毒', '医疗器械', '美国', 'FDA certified, non-toxic medical grade material', 'FDA'),
('精度等级0.01mm', '精密测量', '德国', 'precision grade 0.01mm, DIN standard compliant', 'DIN'),
('原厂适配', '汽车配件', '日本', 'OEM compatible, JIS auto parts standard compliant', 'JIS');

-- 示例地域化场景数据
INSERT INTO `regional_scene_library` (`scene_type`, `target_market`, `scene_description`, `applicable_category`, `emotion_keywords`) VALUES
('小户型收纳', '日本', '日式小户型橱柜专属收纳盒，分层设计节省80%空间，适配和风家居风格', '家居软装', '简约、实用、空间优化'),
('热带气候适配', '东南亚', '热带高温适配，静音设计适合卧室/租房使用，USB充电便携移动', '消费电子', '便捷、舒适、实用'),
('家庭露营', '美国', '家庭野餐/露营必备，折叠设计便于车载，承重适配4人家庭使用', '户外用品', '温馨、便捷、家庭时光'),
('开放式厨房', '欧洲', '适配欧洲开放式厨房设计，静音运行不打扰家庭聚会', '厨房家电', '温馨、便捷、家庭氛围');

-- 示例合规规则数据（注意：完整版规则在 V5 有 rule_code 唯一；这里用 ON DUPLICATE）
INSERT INTO `compliance_rule_library` (`rule_code`, `target_market`, `category`, `rule_type`, `rule_content`, `replacement_term`, `regulation_source`, `severity`, `description`, `example_violation`, `example_compliant`, `priority`) VALUES
('EU_MDR_001', '欧盟', '医疗器械', 'forbidden_word', '治疗', '辅助改善', 'EU MDR', 'high',
 '欧盟医疗器械法规禁止使用医疗声明词汇',
 '本产品可以治疗高血压',
 '本产品可以辅助改善血压状况', 10),
('EU_MDR_002', '欧盟', '医疗器械', 'forbidden_word', '治愈', '支持健康', 'EU MDR', 'high',
 '禁止使用治愈等绝对性医疗声明',
 '可以治愈疾病',
 '可以支持身体健康', 10),
('FDA_FOOD_001', '美国', '食品', 'forbidden_word', '延年益寿', '天然食材，均衡营养补充', 'FDA', 'high',
 'FDA禁止食品使用医疗声明',
 '延年益寿的保健品',
 '天然食材，均衡营养补充', 10),
('FDA_COSMETIC_001', '美国', '美妆个护', 'forbidden_word', '美白祛痘', '温和成分适配敏感肌，改善肌肤暗沉', 'FDA', 'high',
 'FDA对化妆品功效声明有严格限制',
 '美白祛痘产品',
 '温和成分适配敏感肌，改善肌肤暗沉', 10),
('JP_FOOD_001', '日本', '食品', 'requirement', '原产地标注', '必须标注原产地', '日本食品标签法', 'high',
 '日本食品标签法要求标注原产地',
 NULL,
 '原产地：中国', 8),
('EU_CSAR_001', '欧盟', '美妆个护', 'restricted_word', '抗衰老', '需要相关认证', 'EU CSAR', 'medium',
 '抗衰老等功效声明需要提供科学证据',
 '抗衰老精华',
 '建议：需要提供相关认证才能使用此词汇', 7),
('FDA_MEDICAL_001', '美国', '医疗器械', 'certification', 'FDA认证', '必须通过FDA认证', 'FDA', 'high',
 '医疗器械必须通过FDA认证才能销售',
 'FDA认证的医疗设备',
 '必须通过FDA Class II认证', 10)
ON DUPLICATE KEY UPDATE
replacement_term=VALUES(replacement_term),
regulation_source=VALUES(regulation_source),
severity=VALUES(severity),
description=VALUES(description),
example_violation=VALUES(example_violation),
example_compliant=VALUES(example_compliant),
priority=VALUES(priority);

-- 示例违规案例（不做去重，作为一次性导入即可）
INSERT INTO `compliance_violation_case`
(`rule_id`, `violation_text`, `violation_context`, `suggested_fix`, `status`) VALUES
(1, '治疗', '本产品可以治疗高血压', '建议替换为"辅助改善"', 0),
(3, '延年益寿', '延年益寿的保健品', '建议替换为"天然食材，均衡营养补充"', 0);

-- 默认风格模板（表无唯一约束在 template_name 上，重复导入会产生重复；因此只建议导入一次）
INSERT INTO `brand_style_template` (`template_name`, `style_type`, `industry`, `template_json`, `description`, `is_system`) VALUES
('专业信任型-通用', '专业信任型', '通用',
'{\"styleProfile\":{\"styleType\":\"专业信任型\",\"tone\":{\"formality\":\"正式\",\"warmth\":\"中性\",\"energy\":\"中等活力\"},\"personality\":[\"专业\",\"可靠\",\"权威\"],\"keywords\":[\"专业\",\"可靠\",\"权威\",\"认证\",\"标准\"]},\"translationRules\":{\"sentenceLength\":\"中等\",\"punctuationStyle\":\"标准\"}}',
'专业信任型风格模板，适用于B2B、工业品等', 1),
('高感知身份型-通用', '高感知身份型', '通用',
'{\"styleProfile\":{\"styleType\":\"高感知身份型\",\"tone\":{\"formality\":\"正式\",\"warmth\":\"中性\",\"energy\":\"低活力\"},\"personality\":[\"精致\",\"高端\",\"优雅\"],\"keywords\":[\"尊贵\",\"独特\",\"精致\",\"品味\",\"身份\"]},\"translationRules\":{\"sentenceLength\":\"长句\",\"punctuationStyle\":\"丰富\"}}',
'高感知身份型风格模板，适用于奢侈品、高端品牌', 1),
('情感共鸣型-通用', '情感共鸣型', '通用',
'{\"styleProfile\":{\"styleType\":\"情感共鸣型\",\"tone\":{\"formality\":\"半正式\",\"warmth\":\"温暖\",\"energy\":\"高活力\"},\"personality\":[\"温暖\",\"亲切\",\"人性化\"],\"keywords\":[\"情感\",\"故事\",\"温暖\",\"共鸣\",\"人性\"]},\"translationRules\":{\"sentenceLength\":\"中等\",\"punctuationStyle\":\"标准\"}}',
'情感共鸣型风格模板，适用于快消品、生活方式品牌', 1),
('性价比导向型-通用', '性价比导向型', '通用',
'{\"styleProfile\":{\"styleType\":\"性价比导向型\",\"tone\":{\"formality\":\"半正式\",\"warmth\":\"中性\",\"energy\":\"中等活力\"},\"personality\":[\"实用\",\"可靠\",\"实惠\"],\"keywords\":[\"实惠\",\"性价比\",\"实用\",\"优惠\",\"价值\"]},\"translationRules\":{\"sentenceLength\":\"短句\",\"punctuationStyle\":\"简洁\"}}',
'性价比导向型风格模板，适用于大众消费品、电商平台', 1),
('创新科技型-通用', '创新科技型', '通用',
'{\"styleProfile\":{\"styleType\":\"创新科技型\",\"tone\":{\"formality\":\"半正式\",\"warmth\":\"中性\",\"energy\":\"高活力\"},\"personality\":[\"创新\",\"科技\",\"前沿\"],\"keywords\":[\"创新\",\"科技\",\"智能\",\"前沿\",\"未来\"]},\"translationRules\":{\"sentenceLength\":\"中等\",\"punctuationStyle\":\"标准\"}}',
'创新科技型风格模板，适用于科技产品、智能设备', 1);

-- 元数据示例
INSERT IGNORE INTO `meta_namespace` (`code`, `name`, `description`) VALUES
('default', '默认命名空间', '默认租户/环境使用');

INSERT IGNORE INTO `meta_field_def`
(`namespace_code`, `field_code`, `field_name`, `field_type`, `description`, `is_required_default`, `validation_json`)
VALUES
('default', 'title', '标题', 'string', '商品标题/Listing Title', 1, '{\"maxLength\":200}'),
('default', 'bullet_points', '五点描述', 'array', '要点列表', 0, '{\"maxItems\":5}'),
('default', 'description', '详情描述', 'string', '商品详情描述', 0, '{\"maxLength\":2000}'),
('default', 'size', '尺码', 'enum', '服装尺码', 0, '{\"enum\":[\"XS\",\"S\",\"M\",\"L\",\"XL\"]}'),
('default', 'material', '材质', 'string', '材质/面料', 0, NULL),
('default', 'price', '价格', 'decimal', '价格', 0, '{\"minimum\":0}'),
('default', 'origin', '原产地', 'string', '原产地标注（食品等）', 0, NULL);

INSERT IGNORE INTO `meta_category`
(`namespace_code`, `category_code`, `category_name`, `description`, `battlefield_type`, `tags`)
VALUES
('default', 'CLOTHING', '服装', '服饰类目（潮流/国潮/街头风等）', '高感知身份型', '服装,潮流,Z世代'),
('default', 'FOOD', '食品', '食品类目（合规敏感）', '合规敏感型', '食品,高风险,合规');

INSERT IGNORE INTO `meta_market`
(`namespace_code`, `market_code`, `market_name`, `language`, `currency`, `date_format`, `number_format`, `locale_json`)
VALUES
('default', 'US', '美国', 'en', 'USD', 'MM/DD/YYYY', '1,234.56', '{\"unitSystem\":\"imperial\",\"timezone\":\"America/Los_Angeles\"}'),
('default', 'JP', '日本', 'ja', 'JPY', 'YYYY/MM/DD', '1,234', '{\"unitSystem\":\"metric\",\"timezone\":\"Asia/Tokyo\"}'),
('default', 'EU', '欧盟', 'en', 'EUR', 'DD/MM/YYYY', '1.234,56', '{\"unitSystem\":\"metric\",\"timezone\":\"Europe/Berlin\"}');

INSERT IGNORE INTO `meta_category_field`
(`namespace_code`, `category_code`, `field_code`, `is_enabled`, `is_required`, `display_order`, `ui_schema_json`)
VALUES
('default', 'CLOTHING', 'title', 1, 1, 1, '{\"widget\":\"input\",\"placeholder\":\"输入商品标题\"}'),
('default', 'CLOTHING', 'size', 1, 0, 10, '{\"widget\":\"select\"}'),
('default', 'CLOTHING', 'material', 1, 0, 20, '{\"widget\":\"input\"}'),
('default', 'CLOTHING', 'bullet_points', 1, 0, 30, '{\"widget\":\"textarea\"}'),
('default', 'FOOD', 'title', 1, 1, 1, '{\"widget\":\"input\"}'),
('default', 'FOOD', 'origin', 1, 1, 10, '{\"widget\":\"input\",\"placeholder\":\"例如：中国\"}');

INSERT IGNORE INTO `meta_market_field`
(`namespace_code`, `market_code`, `field_code`, `field_name_local`, `unit`, `format`, `enum_mapping_json`)
VALUES
('default', 'US', 'price', 'Price', NULL, 'currency', '{\"currency\":\"USD\"}'),
('default', 'JP', 'price', '価格', NULL, 'currency', '{\"currency\":\"JPY\"}'),
('default', 'EU', 'price', 'Price', NULL, 'currency', '{\"currency\":\"EUR\"}'),
('default', 'US', 'size', 'Size', NULL, NULL, NULL),
('default', 'JP', 'size', 'サイズ', NULL, NULL, NULL);

INSERT IGNORE INTO `meta_adaptation_rule`
(`namespace_code`, `rule_code`, `source_category`, `source_market`, `target_category`, `target_market`, `field_mappings_json`, `translation_rules_json`, `priority`)
VALUES
('default', 'CLOTHING_US_TO_JP', 'CLOTHING', 'US', 'CLOTHING', 'JP',
 '[
   {\"sourceField\":\"size\",\"targetField\":\"size\",\"transformation\":\"direct\"},
   {\"sourceField\":\"price\",\"targetField\":\"price\",\"transformation\":\"currency_conversion\",\"params\":{\"from\":\"USD\",\"to\":\"JPY\",\"rate\":150}},
   {\"sourceField\":\"title\",\"targetField\":\"title\",\"transformation\":\"direct\"}
 ]',
 '{\"battlefield\":\"高感知身份型\",\"styleAdjustment\":\"日式简约风格\"}',
 10);

-- SaaS 套餐种子数据
INSERT INTO `saas_plan` (`plan_code`, `plan_name`, `description`, `status`) VALUES
('free', '免费版', '体验用：低配额、核心能力可试用', 1),
('standard', '标准版', '适合中小卖家：支持批量、分析面板、较高配额', 1),
('enterprise', '企业版', '适合团队与高并发：更高配额/更高权限/可扩展', 1)
ON DUPLICATE KEY UPDATE plan_name=VALUES(plan_name), description=VALUES(description), status=VALUES(status);

INSERT INTO `saas_plan_feature` (`plan_code`, `feature_key`, `enabled`) VALUES
('free', 'brand.style_hub', 1),
('free', 'translation.single', 1),
('free', 'translation.batch', 0),
('free', 'analytics.panel', 0),
('free', 'compliance.check', 1),
('standard', 'brand.style_hub', 1),
('standard', 'translation.single', 1),
('standard', 'translation.batch', 1),
('standard', 'analytics.panel', 1),
('standard', 'compliance.check', 1),
('enterprise', 'brand.style_hub', 1),
('enterprise', 'translation.single', 1),
('enterprise', 'translation.batch', 1),
('enterprise', 'analytics.panel', 1),
('enterprise', 'compliance.check', 1),
('enterprise', 'team.members', 1)
ON DUPLICATE KEY UPDATE enabled=VALUES(enabled);

INSERT INTO `saas_plan_quota` (`plan_code`, `quota_key`, `quota_limit`, `period`) VALUES
('free', 'ai.calls.monthly', 200, 'monthly'),
('free', 'translation.chars.monthly', 200000, 'monthly'),
('free', 'brands.max', 1, 'none'),
('standard', 'ai.calls.monthly', 5000, 'monthly'),
('standard', 'translation.chars.monthly', 5000000, 'monthly'),
('standard', 'brands.max', 10, 'none'),
('enterprise', 'ai.calls.monthly', -1, 'monthly'),
('enterprise', 'translation.chars.monthly', -1, 'monthly'),
('enterprise', 'brands.max', -1, 'none')
ON DUPLICATE KEY UPDATE quota_limit=VALUES(quota_limit), period=VALUES(period);

-- RBAC 权限字典种子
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

-- 增值服务商品种子
INSERT INTO `value_added_service`
(`service_code`,`service_name`,`service_type`,`price_cents`,`currency`,`description`,`deliver_sla_hours`,`status`,`config_json`)
VALUES
('trademark_screening','商标筛查（初筛）','one_off',19900,'CNY','基于商标库/相似度模型的近似冲突初筛，输出命中与风险等级',24,1,JSON_OBJECT('defaultJurisdiction','US','defaultNiceClass','35')),
('industry_pack','行业包（语义库+合规模板）','pack',49900,'CNY','开通指定行业的术语库/场景库/合规模板（按市场/品类）',24,1,JSON_OBJECT('deliver','enable_entitlement')),
('insight_report','数据洞察报告（定制）','report',99900,'CNY','输出市场/竞品/效果综合洞察与优化建议（PDF/链接）',72,1,JSON_OBJECT('template','standard_v1'))
ON DUPLICATE KEY UPDATE
service_name=VALUES(service_name),
service_type=VALUES(service_type),
price_cents=VALUES(price_cents),
currency=VALUES(currency),
description=VALUES(description),
deliver_sla_hours=VALUES(deliver_sla_hours),
status=VALUES(status),
config_json=VALUES(config_json);

-- 分析面板示例数据（一次性导入）
INSERT INTO `market_data` (`market`, `category`, `keyword`, `search_volume`, `trend`, `trend_percentage`, `competition_level`, `data_date`) VALUES
('美国', '服装', 'retro Chinese street style', 5000, '上升', 15.5, '中', CURDATE()),
('美国', '服装', 'indie designer', 3000, '上升', 8.2, '低', CURDATE()),
('日本', '服装', '에스테틱 스트릿 웨어', 2000, '平稳', 2.1, '中', CURDATE()),
('美国', '五金工具', 'high-strength alloy', 1500, '下降', -5.3, '高', CURDATE());

INSERT INTO `competitor_data` (`competitor_name`, `category`, `platform`, `market`, `keyword_strategy`, `price_min`, `price_max`, `rating`, `review_count`, `battlefield_type`) VALUES
('竞品A', '服装', 'Amazon', '美国', '[\"street style\", \"urban fashion\", \"retro\"]', 50.00, 100.00, 4.5, 1200, '高感知身份型'),
('竞品B', '五金工具', 'Amazon', '美国', '[\"industrial grade\", \"ASTM certified\", \"heavy duty\"]', 30.00, 80.00, 4.3, 800, '专业信任型'),
('竞品C', '家居软装', 'Amazon', '日本', '[\"small space\", \"minimalist\", \"storage\"]', 20.00, 60.00, 4.6, 1500, '场景生活型');

INSERT INTO `cultural_hotspot` (`market`, `hotspot_title`, `hotspot_content`, `hotspot_type`, `related_keywords`, `impact_level`, `start_date`, `end_date`) VALUES
('美国', 'Y2K Fashion Revival', 'Y2K时尚风格复兴，千禧年风格重新流行', '时尚', 'Y2K,fashion,retro,millennial', '高', DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_ADD(CURDATE(), INTERVAL 30 DAY)),
('日本', '极简收纳趋势', '日式极简收纳风格持续流行', '生活方式', 'minimalist,storage,organization,Japanese style', '中', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_ADD(CURDATE(), INTERVAL 60 DAY));

-- 商标示例数据（一次性导入）
INSERT INTO `trademark_registry` (`name`, `name_norm`, `jurisdiction`, `nice_class`, `status`, `owner`, `registration_no`, `source`)
VALUES
('ZHIYI', 'zhiyi', 'US', '35', 'active', 'Example Inc.', 'US1234567', 'manual'),
('QIANMIAN', 'qianmian', 'JP', '35', 'active', 'Example Co.,Ltd.', 'JP20240001', 'manual'),
('智译千面', '智译千面', 'CN', '35', 'pending', '示例公司', 'CN20240001', 'manual');

