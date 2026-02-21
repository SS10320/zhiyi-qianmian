package com.zhiyiqianmian.common.util;

import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis工具类 - 数据层
 * 提供缓存操作的便捷方法
 */
@Component
public class RedisUtil {

    // 当前阶段先不提供真正的 Redis 操作，避免引入 Redis 依赖导致启动失败。
    // 这些方法改为“空实现/占位实现”，后续按生产需求再接入真实 Redis。

    public void set(String key, Object value) {}

    public void set(String key, Object value, long timeout, TimeUnit unit) {}

    public Object get(String key) { return null; }

    public void delete(String key) {}

    public Boolean hasKey(String key) { return false; }

    public Boolean expire(String key, long timeout, TimeUnit unit) { return false; }

    public Long getExpire(String key) { return -1L; }
}
