package com.zhiyiqianmian.common.config;

import org.springframework.context.annotation.Configuration;

/**
 * Redis配置 - 数据层
 * 提供缓存和分布式锁支持
 */
@Configuration
public class RedisConfig {
    // 本阶段不再提供 RedisTemplate Bean，避免引入 Redis 依赖导致 Spring Data 冲突。
    // 后续如果需要缓存/分布式锁，再按生产环境要求单独开启。
}
