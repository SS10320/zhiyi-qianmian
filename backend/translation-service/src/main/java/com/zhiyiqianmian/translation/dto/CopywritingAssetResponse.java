package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CopywritingAssetResponse {
    private Long id;
    private Long userId;
    private Long brandId;
    private String category;
    private String battlefield;
    private String market;
    private String platform;
    private String assetType;
    private String sourceLang;
    private String targetLang;
    private Integer status;
    private String currentVersion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

