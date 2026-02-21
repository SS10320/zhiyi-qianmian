package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class WechatNativePrepayRequest {
    private Long orgId;
    private Long userId;
    private String bizType; // subscription/value_added
    private String bizRef;  // plan_code 或增值服务订单号
    private Long amountCents;
    private String description;
}

