package com.zhiyiqianmian.brand.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 品牌响应DTO
 */
@Data
public class BrandResponse {
    private Long id;
    private Long userId;
    private String name;
    private String style;
    private String description;
    private BrandProfileDTO profile;
    private String currentVersion;
    private Integer status;
    private Integer isDefault;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
