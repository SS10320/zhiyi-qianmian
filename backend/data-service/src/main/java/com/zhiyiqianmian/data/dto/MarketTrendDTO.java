package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 市场趋势DTO
 */
@Data
public class MarketTrendDTO {
    private String targetMarket;
    private String category;
    private List<TrendPoint> trends;
    private Map<String, Object> statistics;
    
    @Data
    public static class TrendPoint {
        private String date;
        private Double value;
        private String direction;  // up/down/stable
    }
}
