package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CopywritingVariantResponse {
    private Long id;
    private Long assetId;
    private String baseVersion;
    private String platform;
    private String variantKey;
    private String constraintsJson;
    private String outputJson;
    private String outputText; // 返回时解密
    private LocalDateTime createdAt;
}

