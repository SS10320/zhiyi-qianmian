package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据DTO
 */
@Data
public class DashboardDataDTO {
    private MarketTrendDTO marketTrends;
    private CompetitorAnalysisDTO competitorAnalysis;
    private EffectStatisticsDTO effectStatistics;
    private List<OptimizationSuggestionDTO> suggestions;
    private Map<String, Object> summary;
}
