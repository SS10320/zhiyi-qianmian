package com.zhiyiqianmian.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ValueAddedOrderResponse {
    private String orderNo;
    private Long userId;
    private Long brandId;
    private String serviceCode;
    private Integer quantity;
    private Long amountCents;
    private String currency;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}

