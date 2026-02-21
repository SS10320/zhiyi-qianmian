package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class ValueAddedOrderCreateRequest {
    private Long userId;
    private Long brandId;
    private String serviceCode;
    private Integer quantity;
    /**
     * 服务请求参数（JSON字符串）
     * - trademark_screening：{ "query":"xxx","jurisdiction":"US","niceClass":"35" }
     * - industry_pack：{ "category":"医疗器械","market":"美国" }
     * - insight_report：{ "market":"JP","category":"家居","range":"30d" }
     */
    private String requestPayloadJson;
}

