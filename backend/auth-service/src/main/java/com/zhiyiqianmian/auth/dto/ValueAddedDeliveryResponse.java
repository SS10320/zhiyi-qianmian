package com.zhiyiqianmian.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ValueAddedDeliveryResponse {
    private String orderNo;
    private String status;
    private String resultPayloadJson;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
}

