package com.zhiyiqianmian.brand;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cache.CacheAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 品牌管理服务启动类
 */
@SpringBootApplication(
    exclude = {
        RedisAutoConfiguration.class,
        RedisReactiveAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class,
        CacheAutoConfiguration.class
    },
    scanBasePackages = {
        "com.zhiyiqianmian.brand",
        "com.zhiyiqianmian.common"
    }
)
@EnableDiscoveryClient
@MapperScan("com.zhiyiqianmian.brand.mapper")
public class BrandServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BrandServiceApplication.class, args);
    }
}
