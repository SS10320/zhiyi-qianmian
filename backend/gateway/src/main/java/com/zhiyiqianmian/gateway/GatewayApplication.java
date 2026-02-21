package com.zhiyiqianmian.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API网关服务启动类
 * 
 * 注意：明确指定 scanBasePackages，避免扫描到其他模块的配置类
 */
@SpringBootApplication(scanBasePackages = "com.zhiyiqianmian.gateway")  // 明确指定只扫描 gateway 包，避免多模块冲突
@EnableDiscoveryClient
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
