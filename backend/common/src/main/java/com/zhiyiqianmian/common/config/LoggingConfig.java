package com.zhiyiqianmian.common.config;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * 日志配置 - 基础设施层
 * 统一日志格式和输出
 */
@Configuration
public class LoggingConfig {

    @PostConstruct
    public void init() {
        // 日志配置已在logback-spring.xml中完成
        // 这里可以添加动态配置逻辑
    }
}
