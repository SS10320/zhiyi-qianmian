package com.zhiyiqianmian.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component  // 使用 @Component 而不是 @Configuration，避免配置类冲突
@ConfigurationProperties(prefix = "wechatpay")
public class WechatpayProperties {
    private String mchId;
    private String appId;
    private String apiV3Key;
    private String mchSerialNo;
    private String privateKeyPath;
    private String notifyUrl;
}

