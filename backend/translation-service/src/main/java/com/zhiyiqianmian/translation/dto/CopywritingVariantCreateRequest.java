package com.zhiyiqianmian.translation.dto;

import lombok.Data;

@Data
public class CopywritingVariantCreateRequest {
    private Long assetId;
    private String baseVersion;
    private String platform;
    private String variantKey;
    private String constraintsJson;
    private String outputJson;
    private String outputText; // 将加密存储
}

