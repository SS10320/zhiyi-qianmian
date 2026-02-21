package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class SubscribeRequest {
    private Long userId;
    private String planCode; // free/standard/enterprise
    /**
     * 订阅时长（月），仅用于演示（企业版也可以传 0 表示长期）
     */
    private Integer months;
}

