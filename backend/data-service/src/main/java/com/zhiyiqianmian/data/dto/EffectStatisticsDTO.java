package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 效果统计DTO
 */
@Data
public class EffectStatisticsDTO {
    private Long brandId;
    private String battlefieldType;
    private Map<String, Object> overallStats;
    private List<MetricData> metrics;
    private List<TrendData> trends;
    
    @Data
    public static class MetricData {
        private String metricType;
        private Double value;
        private Double changeRate;
        private String trend;
    }
    
    @Data
    public static class TrendData {
        private String date;
        private Map<String, Double> values;
    }
}
