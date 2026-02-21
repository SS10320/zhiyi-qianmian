package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class ValueAddedServiceResponse {
    private String serviceCode;
    private String serviceName;
    private String serviceType;
    private Long priceCents;
    private String currency;
    private String description;
    private Integer deliverSlaHours;
    private Integer status;
    private String configJson;
}

