package com.zhiyiqianmian.common.config;

import org.springframework.context.annotation.Configuration;

/**
 * Actuator监控配置 - 基础设施层
 * 提供健康检查、应用信息等监控端点
 * 
 * 注意：Spring Boot Actuator会自动配置
 * 可通过application.yml配置端点暴露
 */
@Configuration
public class ActuatorConfig {
    // Spring Boot Actuator会自动配置
    // 可通过application.yml配置端点暴露
}
