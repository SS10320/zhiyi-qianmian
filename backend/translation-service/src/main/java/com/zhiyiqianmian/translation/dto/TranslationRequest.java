package com.zhiyiqianmian.translation.dto;

import lombok.Data;

/**
 * 转译请求DTO（扩展）
 */
@Data
public class TranslationRequest {
    /**
     * 原始文本
     */
    private String sourceText;

    /**
     * 源语言
     */
    private String sourceLang = "zh";

    /**
     * 目标语言
     */
    private String targetLang = "en";

    /**
     * 品牌ID
     */
    private Long brandId;

    /**
     * 品牌风格
     */
    private String brandStyle;

    /**
     * 上下文信息
     */
    private String context;

    /**
     * 平台类型（Amazon、eBay等）
     */
    private String platform;

    /**
     * 品类
     */
    private String category;

    /**
     * 战场类型（可选，如果不提供则自动识别）
     */
    private String battlefield;

    /**
     * 目标市场
     */
    private String targetMarket;
}
