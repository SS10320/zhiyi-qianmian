package com.zhiyiqianmian.brand.dto;

import lombok.Data;

/**
 * 创建品牌请求DTO
 */
@Data
public class BrandCreateRequest {
    /**
     * 品牌名称
     */
    private String name;

    /**
     * 品牌描述
     */
    private String description;

    /**
     * 品牌档案（可选，如果不提供则使用智能生成）
     */
    private BrandProfileDTO profile;

    /**
     * 是否使用模板生成
     */
    private Boolean useTemplate;

    /**
     * 模板ID（如果使用模板）
     */
    private Long templateId;

    /**
     * 风格类型（用于智能生成）
     */
    private String styleType;

    /**
     * 行业类型（用于智能生成）
     */
    private String industry;
}
