package com.zhiyiqianmian.translation.dto;

import lombok.Data;

@Data
public class CopywritingAssetCreateRequest {
    private Long userId;
    private Long brandId;
    private String category;
    private String battlefield;
    private String market;
    private String platform;
    private String assetType;
    private String sourceLang;
    private String targetLang;
}

