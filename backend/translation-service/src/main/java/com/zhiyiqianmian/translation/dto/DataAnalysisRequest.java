package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.util.List;

/**
 * 数据分析请求 DTO
 */
@Data
public class DataAnalysisRequest {
    
    /**
     * 查询类型：trend（趋势分析）、summary（数据摘要）、anomaly（异常检测）、custom（自定义查询）
     */
    private String queryType;
    
    /**
     * 商品ID或ASIN列表（可选）
     */
    private List<String> productIds;
    
    /**
     * 关键词（用于搜索商品）
     */
    private String keyword;
    
    /**
     * 时间范围：7d（最近7天）、30d（最近30天）、90d（最近90天）、custom（自定义）
     */
    private String timeRange;
    
    /**
     * 自定义开始日期（格式：YYYY-MM-DD）
     */
    private String startDate;
    
    /**
     * 自定义结束日期（格式：YYYY-MM-DD）
     */
    private String endDate;
    
    /**
     * 自然语言查询（用于 AI 分析）
     */
    private String naturalLanguageQuery;
    
    /**
     * 分析维度：sales（销售）、price（价格）、rank（排名）、reviews（评论）
     */
    private String analysisDimension;
}
