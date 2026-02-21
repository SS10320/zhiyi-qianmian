package com.zhiyiqianmian.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SubscriptionResponse {
    private Long userId;
    private String planCode;
    private String status;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
}

