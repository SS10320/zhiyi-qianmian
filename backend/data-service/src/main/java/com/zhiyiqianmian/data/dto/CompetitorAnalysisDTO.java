package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 竞品分析DTO
 */
@Data
public class CompetitorAnalysisDTO {
    private String category;
    private String targetMarket;
    private List<CompetitorInfo> competitors;
    private Map<String, Object> comparison;
    private List<String> suggestions;

    @Data
    public static class CompetitorInfo {
        private String name;
        private Integer ranking;
        private Double score;
        private Map<String, Object> keywords;
        private Map<String, Object> strategy;
    }
}
