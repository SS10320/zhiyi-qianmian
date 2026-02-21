package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据分析响应 DTO
 */
@Data
public class DataAnalysisResponse {
    
    /**
     * 查询ID
     */
    private String queryId;
    
    /**
     * 查询类型
     */
    private String queryType;
    
    /**
     * AI 分析结果
     */
    private AIAnalysisResult aiAnalysis;
    
    /**
     * 数据摘要
     */
    private DataSummary summary;
    
    /**
     * 可视化数据（用于 ECharts 等图表库）
     */
    private VisualizationData visualization;
    
    /**
     * 原始数据（可选，用于调试）
     */
    private Map<String, Object> rawData;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    /**
     * AI 分析结果
     */
    @Data
    public static class AIAnalysisResult {
        /**
         * 核心洞察（2-3句话总结）
         */
        private String insights;
        
        /**
         * 关键发现（3-5个要点）
         */
        private List<String> keyFindings;
        
        /**
         * 建议行动（3-5条具体建议）
         */
        private List<String> recommendations;
        
        /**
         * 置信度（0-1）
         */
        private Double confidence;
        
        /**
         * 趋势预测（如果有）
         */
        private String trendPrediction;
    }
    
    /**
     * 数据摘要
     */
    @Data
    public static class DataSummary {
        /**
         * 总销售额
         */
        private Double totalSales;
        
        /**
         * 平均价格
         */
        private Double avgPrice;
        
        /**
         * 总销量
         */
        private Long totalQuantity;
        
        /**
         * 商品数量
         */
        private Integer productCount;
        
        /**
         * 平均排名
         */
        private Double avgRank;
        
        /**
         * 平均评分
         */
        private Double avgRating;
    }
    
    /**
     * 可视化数据
     */
    @Data
    public static class VisualizationData {
        /**
         * 图表类型：line（折线图）、bar（柱状图）、pie（饼图）、table（表格）
         */
        private String chartType;
        
        /**
         * 时间序列数据（用于折线图）
         */
        private List<TimeSeriesPoint> timeSeries;
        
        /**
         * 分类数据（用于柱状图、饼图）
         */
        private List<CategoryData> categories;
        
        /**
         * 图表配置（ECharts option）
         */
        private Map<String, Object> chartConfig;
    }
    
    /**
     * 时间序列数据点
     */
    @Data
    public static class TimeSeriesPoint {
        private String date;
        private Double value;
        private Map<String, Object> metrics;
    }
    
    /**
     * 分类数据
     */
    @Data
    public static class CategoryData {
        private String name;
        private Double value;
        private Map<String, Object> details;
    }
}
