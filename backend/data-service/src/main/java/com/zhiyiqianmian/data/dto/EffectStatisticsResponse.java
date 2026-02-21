package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 效果统计响应DTO
 */
@Data
public class EffectStatisticsResponse {
    private Integer totalTranslations;
    private BigDecimal conversionRate;
    private BigDecimal satisfactionScore;
    private Map<String, BattlefieldStats> battlefieldStats;
    private List<String> suggestions;
    private TrendData trendData;

    @Data
    public static class BattlefieldStats {
        private Integer count;
        private BigDecimal conversionRate;
        private BigDecimal satisfactionScore;
    }

    @Data
    public static class TrendData {
        private List<TrendPoint> conversionTrend;
        private List<TrendPoint> satisfactionTrend;
    }

    @Data
    public static class TrendPoint {
        private String date;
        private BigDecimal value;
    }
}
