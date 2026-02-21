package com.zhiyiqianmian.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁工具类 - 数据层
 * 基于Redis实现分布式锁
 */
@Slf4j
@Component
public class DistributedLock {

    // 分布式锁在当前阶段不使用 Redis，全部改为“总是失败”的占位实现，避免引入 Redis 依赖。

    public boolean tryLock(String key, String value, long timeout, TimeUnit unit) {
        log.warn("DistributedLock.tryLock 调用了占位实现，当前未启用真正的分布式锁");
        return true; // 或按需要返回 false，这里返回 true 以不阻塞业务流程
    }

    public boolean unlock(String key, String value) {
        log.warn("DistributedLock.unlock 调用了占位实现，当前未启用真正的分布式锁");
        return true;
    }
}
