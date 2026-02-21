package com.zhiyiqianmian.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/**
 * Nacos服务发现配置 - 基础设施层
 * 配置服务注册与发现
 */
@Slf4j
@Configuration
public class NacosDiscoveryConfig {

    /**
     * 初始化时打印服务发现信息
     */
    @PostConstruct
    public void init() {
        log.info("Nacos服务发现配置已初始化");
        log.info("服务注册地址: localhost:8848");
    }

    @PreDestroy
    public void destroy() {
        log.info("Nacos服务发现配置已销毁");
    }
}
