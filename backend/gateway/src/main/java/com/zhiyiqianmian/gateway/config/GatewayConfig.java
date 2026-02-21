package com.zhiyiqianmian.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 网关路由配置 - 接入层
 * 可以在这里动态配置路由规则
 */
@Configuration
public class GatewayConfig {

    /**
     * 自定义路由配置
     * 注意：如果使用application.yml配置路由，这里可以留空
     * 这里主要用于代码方式配置路由
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 示例：如果需要添加额外的路由规则
                // .route("custom-route", r -> r
                //     .path("/custom/**")
                //     .uri("lb://custom-service"))
                .build();
    }
}
