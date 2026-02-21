package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.List;

/**
 * 市场趋势响应DTO
 */
@Data
public class MarketTrendResponse {
    private List<TrendPoint> trends;
    private List<String> hotKeywords;
    private List<CulturalHotspotDTO> culturalHotspots;
    private MarketSummary summary;

    @Data
    public static class TrendPoint {
        private String date;
        private Integer searchVolume;
        private String trend;
        private Double trendPercentage;
    }

    @Data
    public static class CulturalHotspotDTO {
        private String title;
        private String content;
        private String type;
        private String impactLevel;
        private List<String> relatedKeywords;
    }

    @Data
    public static class MarketSummary {
        private Integer totalSearchVolume;
        private Double averageTrend;
        private String topKeyword;
    }
}
