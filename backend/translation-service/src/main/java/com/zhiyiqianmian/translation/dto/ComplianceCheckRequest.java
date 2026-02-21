package com.zhiyiqianmian.translation.dto;

import lombok.Data;

/**
 * 合规校验请求DTO
 */
@Data
public class ComplianceCheckRequest {
    /**
     * 待校验文本
     */
    private String text;

    /**
     * 目标市场
     */
    private String market;

    /**
     * 品类
     */
    private String category;

    /**
     * 平台
     */
    private String platform;

    /**
     * 品牌ID（可选）
     */
    private Long brandId;
}
