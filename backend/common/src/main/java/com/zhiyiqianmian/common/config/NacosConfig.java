package com.zhiyiqianmian.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

/**
 * Nacos配置 - 基础设施层
 * 服务注册与配置中心配置
 * 
 * 注意：DiscoveryClient由Spring Cloud自动配置，无需手动创建Bean
 */
@Slf4j
@Configuration
public class NacosConfig {
    // DiscoveryClient由Spring Cloud自动配置，无需手动创建Bean
}
