package com.zhiyiqianmian.brand.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 品牌档案DTO
 * 对应JSON Schema结构
 */
@Data
public class BrandProfileDTO {
    /**
     * 品牌基本信息
     */
    private BrandInfo brandInfo;

    /**
     * 风格画像
     */
    private StyleProfile styleProfile;

    /**
     * 转译规则
     */
    private TranslationRules translationRules;

    /**
     * 平台设置
     */
    private Map<String, Object> platformSettings;

    /**
     * 元数据
     */
    private Metadata metadata;

    @Data
    public static class BrandInfo {
        private String name;
        private String industry;
        private List<String> targetMarket;
        private String brandSlogan;
        private String brandStory;
    }

    @Data
    public static class StyleProfile {
        private String styleType;
        private Tone tone;
        private List<String> personality;
        private List<String> colorPalette;
        private List<String> keywords;
    }

    @Data
    public static class Tone {
        private String formality;  // 正式程度
        private String warmth;      // 温度感
        private String energy;      // 活力程度
    }

    @Data
    public static class TranslationRules {
        private Map<String, String> preferredTerms;
        private List<String> forbiddenTerms;
        private String sentenceLength;
        private String punctuationStyle;
        private CulturalAdaptation culturalAdaptation;
    }

    @Data
    public static class CulturalAdaptation {
        private Boolean useLocalExamples;
        private Boolean adaptUnits;
        private Boolean adaptDateFormats;
    }

    @Data
    public static class Metadata {
        private String version;
        private String createdBy;
        private String createdAt;
        private String updatedBy;
        private String updatedAt;
    }
}
