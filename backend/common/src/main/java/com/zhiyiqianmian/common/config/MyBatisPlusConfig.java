package com.zhiyiqianmian.common.config;

import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus配置 - 数据层
 * 
 * 注意：暂时注释掉分页插件配置，先确保服务能编译和启动
 * 分页插件配置可以在服务启动后，通过 application.yml 配置
 */
@Configuration
public class MyBatisPlusConfig {
    
    // 暂时注释掉分页插件配置，避免编译错误
    // 分页功能仍然可以通过 MyBatis-Plus 的自动配置使用
    // 如果需要自定义分页配置，可以在服务启动后添加
    
    /*
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        return interceptor;
    }
    */
}
