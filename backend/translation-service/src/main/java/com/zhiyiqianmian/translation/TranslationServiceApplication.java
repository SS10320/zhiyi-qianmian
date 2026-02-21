package com.zhiyiqianmian.translation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 转译核心服务启动类
 * 
 * 注意：明确指定 scanBasePackages，避免扫描到其他模块的配置类
 */
@SpringBootApplication(
    exclude = {
        RedisAutoConfiguration.class,
        RedisReactiveAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        CacheAutoConfiguration.class
    },
    scanBasePackages = {
        "com.zhiyiqianmian.translation",  // 当前服务包
        "com.zhiyiqianmian.common"        // common 模块包，确保配置类能被加载
    }
)
@EnableDiscoveryClient
@EnableFeignClients
@MapperScan("com.zhiyiqianmian.translation.mapper")
@EnableScheduling
public class TranslationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TranslationServiceApplication.class, args);
    }
}
