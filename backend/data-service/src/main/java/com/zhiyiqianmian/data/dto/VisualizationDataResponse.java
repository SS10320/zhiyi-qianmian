package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 可视化数据响应DTO
 */
@Data
public class VisualizationDataResponse {
    private DashboardData dashboard;
    private List<ChartData> charts;

    @Data
    public static class DashboardData {
        private Map<String, Object> marketMetrics;
        private Map<String, Object> competitorMetrics;
        private Map<String, Object> effectMetrics;
    }

    @Data
    public static class ChartData {
        private String chartType;  // line/bar/pie/radar/heatmap
        private String title;
        private List<String> labels;
        private List<Dataset> datasets;
        private Map<String, Object> options;
    }

    @Data
    public static class Dataset {
        private String label;
        private List<Object> data;
        private List<String> backgroundColor;  // 支持多个颜色
        private String borderColor;
    }
}
