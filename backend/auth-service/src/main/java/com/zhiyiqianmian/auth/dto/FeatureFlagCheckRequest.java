package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class FeatureFlagCheckRequest {
    private String flagKey;
    private Long userId;
}

