-- 修复 Flyway 失败的迁移
-- 使用方法：mysql -h localhost -P 3307 -u root -p zhiyi_qianmian < fix-flyway-sql.sql

-- 查看失败的迁移
SELECT * FROM flyway_schema_history WHERE success = 0 ORDER BY installed_rank DESC;

-- 删除失败的迁移记录（版本 5）
DELETE FROM flyway_schema_history WHERE version = '5' AND success = 0;

-- 或者删除所有失败的迁移记录
-- DELETE FROM flyway_schema_history WHERE success = 0;

-- 验证修复结果
SELECT * FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 10;
