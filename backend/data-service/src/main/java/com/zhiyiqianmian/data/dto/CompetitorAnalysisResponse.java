package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 竞品分析响应DTO
 */
@Data
public class CompetitorAnalysisResponse {
    private List<CompetitorInfo> competitors;
    private List<String> suggestions;
    private ComparisonSummary summary;

    @Data
    public static class CompetitorInfo {
        private String name;
        private List<String> keywords;
        private String priceRange;
        private BigDecimal rating;
        private Integer reviewCount;
        private String battlefieldType;
        private Integer salesRank;
    }

    @Data
    public static class ComparisonSummary {
        private BigDecimal averagePrice;
        private BigDecimal averageRating;
        private List<String> commonKeywords;
        private List<String> uniqueKeywords;
    }
}
