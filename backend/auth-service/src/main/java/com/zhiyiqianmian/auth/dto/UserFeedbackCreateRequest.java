package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class UserFeedbackCreateRequest {
    private Long userId;
    private Long orgId;
    private String featureKey;
    private String scene;
    private Integer rating;
    private String feedbackType;
    private String content;
    private String metaJson;
}

