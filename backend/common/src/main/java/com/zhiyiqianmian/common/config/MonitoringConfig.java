package com.zhiyiqianmian.common.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 监控配置 - 基础设施层
 * 集成Spring Boot Actuator进行健康检查
 */
@Configuration
public class MonitoringConfig {

    /**
     * 自定义健康检查
     */
    @Bean
    public HealthIndicator customHealthIndicator() {
        return new HealthIndicator() {
            @Override
            public Health health() {
                // 可以添加自定义健康检查逻辑
                // 例如：检查数据库连接、Redis连接等
                return Health.up()
                        .withDetail("status", "UP")
                        .withDetail("description", "智译千面服务运行正常")
                        .build();
            }
        };
    }
}
