package com.zhiyiqianmian.translation.service;

import com.alibaba.fastjson2.JSON;
import com.zhiyiqianmian.translation.client.DataAnalysisDeepSeekClient;
import com.zhiyiqianmian.translation.dto.DataAnalysisRequest;
import com.zhiyiqianmian.translation.dto.DataAnalysisResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据分析服务
 * 基于数据库和 DeepSeek AI 提供数据分析功能
 */
@Slf4j
@Service
public class DataAnalysisService {

    @Autowired
    private DataAnalysisDeepSeekClient dataAnalysisDeepSeekClient;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    /**
     * 执行数据分析查询
     * 
     * @param request 查询请求
     * @param userId 用户ID
     * @return 数据分析响应
     */
    public DataAnalysisResponse analyzeData(DataAnalysisRequest request, Long userId) {
        log.info("开始数据分析: userId={}, queryType={}, analysisDimension={}", 
                userId, request.getQueryType(), request.getAnalysisDimension());

        try {
            // 1. 从数据库获取原始数据
            Map<String, Object> rawData = fetchRawData(request);
            
            // 2. 使用 AI 分析数据
            DataAnalysisResponse.AIAnalysisResult aiAnalysis = performAIAnalysis(request, rawData);
            
            // 3. 构建可视化数据
            DataAnalysisResponse.VisualizationData visualization = buildVisualizationData(rawData, request);
            
            // 4. 提取数据摘要
            DataAnalysisResponse.DataSummary summary = extractSummary(rawData);
            
            // 5. 构建响应
            DataAnalysisResponse response = new DataAnalysisResponse();
            response.setQueryId(UUID.randomUUID().toString());
            response.setQueryType(request.getQueryType());
            response.setRawData(rawData);
            response.setAiAnalysis(aiAnalysis);
            response.setVisualization(visualization);
            response.setSummary(summary);
            response.setTimestamp(System.currentTimeMillis());
            
            log.info("数据分析完成: queryId={}", response.getQueryId());
            return response;
            
        } catch (Exception e) {
            log.error("数据分析失败", e);
            throw new RuntimeException("数据分析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从数据库获取原始数据
     * 注意：需要先创建相应的数据表（如 product_sales, product_prices 等）
     */
    private Map<String, Object> fetchRawData(DataAnalysisRequest request) {
        Map<String, Object> rawData = new HashMap<>();
        
        // 计算时间范围
        LocalDate endDate = LocalDate.now();
        LocalDate startDate;
        
        if ("custom".equals(request.getTimeRange()) && request.getStartDate() != null && request.getEndDate() != null) {
            startDate = LocalDate.parse(request.getStartDate());
            endDate = LocalDate.parse(request.getEndDate());
        } else {
            int days = 30; // 默认30天
            if ("7d".equals(request.getTimeRange())) {
                days = 7;
            } else if ("90d".equals(request.getTimeRange())) {
                days = 90;
            }
            startDate = endDate.minusDays(days);
        }
        
        // 尝试从数据库查询数据
        // 注意：这里假设有 product_sales 表，如果没有，会返回空数据
        try {
            if (jdbcTemplate != null) {
                // 检查表是否存在（这里简化处理，实际应该用更健壮的方式）
                String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'product_sales'";
                Integer tableExists = jdbcTemplate.queryForObject(sql, Integer.class);
                
                if (tableExists != null && tableExists > 0) {
                    // 查询销售数据
                    // TODO: 实现实际的数据库查询逻辑
                    // String querySql = "SELECT * FROM product_sales WHERE date >= ? AND date <= ?";
                    // if (request.getProductIds() != null && !request.getProductIds().isEmpty()) {
                    //     querySql += " AND product_id IN (" + String.join(",", Collections.nCopies(request.getProductIds().size(), "?")) + ")";
                    // }
                    // querySql += " ORDER BY date ASC";
                    
                    List<Map<String, Object>> salesData = new ArrayList<>();
                    // 这里简化处理，实际应该使用参数化查询
                    rawData.put("sales_data", salesData);
                    rawData.put("data_source", "database");
                } else {
                    log.warn("product_sales 表不存在，返回示例数据");
                    rawData.put("data_source", "sample");
                    rawData.put("message", "数据库表尚未创建，当前返回示例数据。请先配置数据源或使用 Metabase 连接数据库。");
                }
            } else {
                log.warn("JdbcTemplate 未配置，返回示例数据");
                rawData.put("data_source", "sample");
            }
        } catch (Exception e) {
            log.warn("查询数据库失败，返回示例数据", e);
            rawData.put("data_source", "sample");
            rawData.put("error", e.getMessage());
        }
        
        // 如果没有数据，生成示例数据用于演示
        if (!rawData.containsKey("sales_data") || ((List<?>) rawData.get("sales_data")).isEmpty()) {
            rawData.put("sales_data", generateSampleData(startDate, endDate));
        }
        
        rawData.put("time_range", Map.of(
            "start_date", startDate.format(DateTimeFormatter.ISO_DATE),
            "end_date", endDate.format(DateTimeFormatter.ISO_DATE)
        ));
        
        return rawData;
    }

    /**
     * 生成示例数据（用于演示）
     */
    private List<Map<String, Object>> generateSampleData(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> sampleData = new ArrayList<>();
        Random random = new Random();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("date", currentDate.format(DateTimeFormatter.ISO_DATE));
            dataPoint.put("sales", 1000 + random.nextInt(500)); // 1000-1500 之间的随机销售额
            dataPoint.put("quantity", 10 + random.nextInt(20)); // 10-30 之间的随机销量
            dataPoint.put("price", 50.0 + random.nextDouble() * 50); // 50-100 之间的随机价格
            sampleData.add(dataPoint);
            currentDate = currentDate.plusDays(1);
        }
        
        return sampleData;
    }

    /**
     * 执行 AI 分析
     */
    private DataAnalysisResponse.AIAnalysisResult performAIAnalysis(
            DataAnalysisRequest request, 
            Map<String, Object> rawData) {
        
        DataAnalysisResponse.AIAnalysisResult aiAnalysis = new DataAnalysisResponse.AIAnalysisResult();
        
        try {
            // 构建 AI 分析提示词
            String prompt = buildAnalysisPrompt(request, rawData);
            
            // 调用 DeepSeek API
            String aiResponse = dataAnalysisDeepSeekClient.analyze(prompt);
            
            // 解析 AI 响应（简化处理，实际可以要求 AI 返回 JSON 格式）
            aiAnalysis.setInsights(aiResponse);
            aiAnalysis.setKeyFindings(extractKeyFindings(aiResponse));
            aiAnalysis.setRecommendations(extractRecommendations(aiResponse));
            aiAnalysis.setConfidence(0.85);
            
        } catch (Exception e) {
            log.warn("AI 分析失败，使用基础分析", e);
            // 降级到基础分析
            aiAnalysis.setInsights("数据获取成功，但AI分析暂时不可用。请检查 DeepSeek API 配置。");
            aiAnalysis.setKeyFindings(extractKeyFindingsFromData(rawData));
            aiAnalysis.setRecommendations(new ArrayList<>());
            aiAnalysis.setConfidence(0.5);
        }
        
        return aiAnalysis;
    }

    /**
     * 构建 AI 分析提示词
     */
    private String buildAnalysisPrompt(DataAnalysisRequest request, Map<String, Object> rawData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的数据分析专家。请分析以下数据并提供洞察。\n\n");
        
        prompt.append("【查询信息】\n");
        prompt.append("查询类型：").append(request.getQueryType()).append("\n");
        if (request.getAnalysisDimension() != null) {
            prompt.append("分析维度：").append(request.getAnalysisDimension()).append("\n");
        }
        if (request.getTimeRange() != null) {
            prompt.append("时间范围：").append(request.getTimeRange()).append("\n");
        }
        if (request.getNaturalLanguageQuery() != null && !request.getNaturalLanguageQuery().isEmpty()) {
            prompt.append("用户问题：").append(request.getNaturalLanguageQuery()).append("\n");
        }
        prompt.append("\n");
        
        prompt.append("【数据摘要】\n");
        prompt.append(JSON.toJSONString(rawData)).append("\n\n");
        
        prompt.append("【分析要求】\n");
        prompt.append("请提供：\n");
        prompt.append("1. 关键洞察（2-3句话总结数据趋势和变化）\n");
        prompt.append("2. 关键发现（3-5个要点，包括增长/下降趋势、异常点等）\n");
        prompt.append("3. 建议行动（3-5条具体建议，基于数据分析结果）\n");
        if ("trend".equals(request.getQueryType())) {
            prompt.append("4. 趋势预测（预测未来一周的可能走势）\n");
        }
        
        return prompt.toString();
    }

    /**
     * 从 AI 响应中提取关键发现（简化处理）
     */
    private List<String> extractKeyFindings(String aiResponse) {
        List<String> findings = new ArrayList<>();
        // 简化处理：按段落分割
        String[] paragraphs = aiResponse.split("\n\n");
        for (String para : paragraphs) {
            if (para.trim().length() > 20 && para.trim().length() < 200) {
                findings.add(para.trim());
            }
            if (findings.size() >= 5) break;
        }
        return findings.isEmpty() ? Arrays.asList("数据分析完成，请查看详细报告。") : findings;
    }

    /**
     * 从 AI 响应中提取建议（简化处理）
     */
    private List<String> extractRecommendations(String aiResponse) {
        List<String> recommendations = new ArrayList<>();
        // 查找包含"建议"、"应该"等关键词的句子
        String[] sentences = aiResponse.split("[。！？\n]");
        for (String sentence : sentences) {
            if ((sentence.contains("建议") || sentence.contains("应该") || sentence.contains("可以")) 
                && sentence.trim().length() > 10) {
                recommendations.add(sentence.trim());
            }
            if (recommendations.size() >= 5) break;
        }
        return recommendations.isEmpty() ? Arrays.asList("定期监控数据变化", "优化商品策略") : recommendations;
    }

    /**
     * 从原始数据中提取关键发现
     */
    private List<String> extractKeyFindingsFromData(Map<String, Object> rawData) {
        List<String> findings = new ArrayList<>();
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> salesData = (List<Map<String, Object>>) rawData.get("sales_data");
        if (salesData != null && !salesData.isEmpty()) {
            findings.add("共分析了 " + salesData.size() + " 条数据记录");
            
            // 计算平均值
            double totalSales = salesData.stream()
                .mapToDouble(d -> ((Number) d.getOrDefault("sales", 0)).doubleValue())
                .sum();
            double avgSales = totalSales / salesData.size();
            findings.add("平均销售额: " + String.format("%.2f", avgSales));
        }
        
        return findings;
    }

    /**
     * 构建可视化数据
     */
    @SuppressWarnings("unchecked")
    private DataAnalysisResponse.VisualizationData buildVisualizationData(
            Map<String, Object> rawData, 
            DataAnalysisRequest request) {
        
        DataAnalysisResponse.VisualizationData visualization = new DataAnalysisResponse.VisualizationData();
        
        // 根据查询类型确定图表类型
        String queryType = request.getQueryType();
        if (queryType == null || queryType.isEmpty()) {
            queryType = "trend";
        }
        
        switch (queryType) {
            case "trend":
                visualization.setChartType("line");
                break;
            case "summary":
                visualization.setChartType("bar");
                break;
            default:
                visualization.setChartType("line");
        }
        
        // 提取时间序列数据
        List<Map<String, Object>> salesData = (List<Map<String, Object>>) rawData.get("sales_data");
        if (salesData != null && !salesData.isEmpty()) {
            List<DataAnalysisResponse.TimeSeriesPoint> timeSeries = new ArrayList<>();
            
            for (Map<String, Object> point : salesData) {
                DataAnalysisResponse.TimeSeriesPoint tsPoint = new DataAnalysisResponse.TimeSeriesPoint();
                tsPoint.setDate((String) point.get("date"));
                Object salesValue = point.get("sales");
                if (salesValue instanceof Number) {
                    tsPoint.setValue(((Number) salesValue).doubleValue());
                }
                tsPoint.setMetrics(point);
                timeSeries.add(tsPoint);
            }
            
            visualization.setTimeSeries(timeSeries);
        }
        
        return visualization;
    }

    /**
     * 提取数据摘要
     */
    @SuppressWarnings("unchecked")
    private DataAnalysisResponse.DataSummary extractSummary(Map<String, Object> rawData) {
        DataAnalysisResponse.DataSummary summary = new DataAnalysisResponse.DataSummary();
        
        List<Map<String, Object>> salesData = (List<Map<String, Object>>) rawData.get("sales_data");
        if (salesData != null && !salesData.isEmpty()) {
            double totalSales = salesData.stream()
                .mapToDouble(d -> ((Number) d.getOrDefault("sales", 0)).doubleValue())
                .sum();
            double avgPrice = salesData.stream()
                .mapToDouble(d -> ((Number) d.getOrDefault("price", 0)).doubleValue())
                .average()
                .orElse(0.0);
            long totalQuantity = salesData.stream()
                .mapToLong(d -> ((Number) d.getOrDefault("quantity", 0)).longValue())
                .sum();
            
            summary.setTotalSales(totalSales);
            summary.setAvgPrice(avgPrice);
            summary.setTotalQuantity(totalQuantity);
            summary.setProductCount(salesData.size());
        }
        
        return summary;
    }
}
