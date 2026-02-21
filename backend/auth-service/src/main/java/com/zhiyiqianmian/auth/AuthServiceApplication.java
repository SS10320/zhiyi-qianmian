package com.zhiyiqianmian.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 认证授权服务启动类
 * 
 * 注意：明确指定 scanBasePackages，避免扫描到其他模块（如 brand-service）的配置类
 */
@SpringBootApplication(
    exclude = {
        RedisAutoConfiguration.class,
        RedisReactiveAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        CacheAutoConfiguration.class  // 禁用缓存自动配置，避免尝试使用 Redis
    },
    scanBasePackages = {
        "com.zhiyiqianmian.auth",    // 当前服务包
        "com.zhiyiqianmian.common"    // common 模块包，确保配置类能被加载
    }
)
@EnableDiscoveryClient  // 启用服务发现，注册到 Nacos
@MapperScan("com.zhiyiqianmian.auth.mapper")
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
