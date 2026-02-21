package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class EntitlementCheckResponse {
    private Long userId;
    private String planCode;
    private String checkType;
    private String key;
    private Boolean allowed;
    private String reason;
    private Long limit;
    private Long used;
    private String period;
}

