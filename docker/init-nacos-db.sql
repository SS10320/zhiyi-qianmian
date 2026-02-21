-- 仅创建 Nacos 配置数据库
-- 注意：此文件仅用于 Docker 初始化，数据库表结构由 Nacos 自动创建
CREATE DATABASE IF NOT EXISTS `nacos_config` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
