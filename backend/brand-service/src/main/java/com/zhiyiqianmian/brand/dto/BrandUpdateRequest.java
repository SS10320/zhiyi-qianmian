package com.zhiyiqianmian.brand.dto;

import lombok.Data;

/**
 * 更新品牌请求DTO
 */
@Data
public class BrandUpdateRequest {
    private String name;
    private String description;
    private BrandProfileDTO profile;
    private String changeLog;  // 变更说明
}
