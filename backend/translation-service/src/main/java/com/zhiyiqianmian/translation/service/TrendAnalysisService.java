package com.zhiyiqianmian.translation.service;

import com.alibaba.fastjson2.JSON;
import com.zhiyiqianmian.translation.client.DataAnalysisDeepSeekClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 趋势分析服务
 *
 * 从 product_sales / product_info 聚合近一段时间的数据，
 * 调用 DeepSeek 做趋势分析，并将结果写入 data_analysis_result 表，
 * 供 Metabase 等 BI 工具直接使用。
 */
@Slf4j
@Service
public class TrendAnalysisService {

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataAnalysisDeepSeekClient dataAnalysisDeepSeekClient;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_DATE;

    /**
     * 运行一次“全量商品”的趋势分析（例如每天定时跑一次）
     *
     * 默认分析最近 30 天的销售趋势。
     */
    public void runDailyTrendAnalysis() {
        if (jdbcTemplate == null) {
            log.warn("JdbcTemplate 未配置，无法执行趋势分析任务");
            return;
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        log.info("开始执行每日趋势分析任务，时间范围: {} - {}", startDate, endDate);

        // 1. 找出在该时间段内有数据的商品
        List<String> productIds = findActiveProductIds(startDate, endDate);
        if (productIds.isEmpty()) {
            log.warn("在 {} - {} 时间段内未找到任何商品数据，跳过趋势分析", startDate, endDate);
            return;
        }

        int successCount = 0;
        int failCount = 0;

        for (String productId : productIds) {
            try {
                analyzeSingleProductTrend(productId, startDate, endDate);
                successCount++;
            } catch (Exception e) {
                failCount++;
                log.error("商品 {} 趋势分析失败", productId, e);
            }
        }

        log.info("每日趋势分析任务完成，成功 {} 个商品，失败 {} 个商品", successCount, failCount);
    }

    /**
     * 对单个商品执行趋势分析
     */
    public void analyzeSingleProductTrend(String productId, LocalDate startDate, LocalDate endDate) {
        if (jdbcTemplate == null) {
            throw new IllegalStateException("JdbcTemplate 未配置，无法执行趋势分析");
        }

        log.info("开始执行商品 {} 的趋势分析，时间范围: {} - {}", productId, startDate, endDate);

        // 1. 聚合该商品的销售数据
        Map<String, Object> rawData = buildRawDataForProduct(productId, startDate, endDate);
        if (!rawData.containsKey("sales_data")) {
            log.warn("商品 {} 在 {} - {} 内无销售数据，跳过", productId, startDate, endDate);
            return;
        }

        // 2. 构建提示词并调用 DeepSeek
        String prompt = buildTrendPrompt(productId, rawData);
        log.debug("商品 {} 的提示词长度: {}", productId, prompt.length());
        
        String aiResponse;
        try {
            aiResponse = dataAnalysisDeepSeekClient.analyze(prompt);
            log.info("商品 {} DeepSeek API 调用成功，响应长度: {}", productId, aiResponse != null ? aiResponse.length() : 0);
        } catch (Exception e) {
            log.error("商品 {} DeepSeek API 调用失败", productId, e);
            throw new RuntimeException("DeepSeek API 调用失败: " + e.getMessage(), e);
        }

        // 3. 解析 AI 响应
        TrendAiResult aiResult = parseAiResponse(aiResponse);
        log.debug("商品 {} AI 响应解析完成，insights长度: {}, keyFindings数量: {}, recommendations数量: {}", 
                productId, 
                aiResult.getInsights() != null ? aiResult.getInsights().length() : 0,
                aiResult.getKeyFindings() != null ? aiResult.getKeyFindings().size() : 0,
                aiResult.getRecommendations() != null ? aiResult.getRecommendations().size() : 0);

        // 4. 将结果写入 data_analysis_result
        try {
            saveResultToDb(null, // 系统任务暂不绑定具体 userId
                    productId,
                    "trend",
                    "sales",
                    "30d",
                    startDate,
                    endDate,
                    aiResult,
                    rawData);
            log.info("商品 {} 趋势分析完成，结果已写入 data_analysis_result", productId);
        } catch (Exception e) {
            log.error("商品 {} 数据写入失败", productId, e);
            throw new RuntimeException("数据写入失败: " + e.getMessage(), e);
        }
    }

    /**
     * 查询在指定时间范围内有销售记录的商品 ID 列表
     */
    private List<String> findActiveProductIds(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT DISTINCT product_id " +
                "FROM product_sales " +
                "WHERE date >= ? AND date <= ? " +
                "ORDER BY product_id";

        return jdbcTemplate.query(sql,
                (rs, rowNum) -> rs.getString("product_id"),
                startDate, endDate);
    }

    /**
     * 为指定商品构建原始数据快照（用于 AI 分析 & 落库）
     */
    private Map<String, Object> buildRawDataForProduct(String productId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> rawData = new HashMap<>();

        // 商品基础信息（如有）
        try {
            String infoSql = "SELECT product_name, brand, category, marketplace, platform " +
                    "FROM product_info " +
                    "WHERE product_id = ? " +
                    "ORDER BY id DESC LIMIT 1";

            List<Map<String, Object>> infoList = jdbcTemplate.query(infoSql, (rs, rowNum) -> {
                Map<String, Object> info = new HashMap<>();
                info.put("product_id", productId);
                info.put("product_name", rs.getString("product_name"));
                info.put("brand", rs.getString("brand"));
                info.put("category", rs.getString("category"));
                info.put("marketplace", rs.getString("marketplace"));
                info.put("platform", rs.getString("platform"));
                return info;
            }, productId);
            
            if (!infoList.isEmpty()) {
                rawData.put("product_info", infoList.get(0));
            }
        } catch (Exception e) {
            log.warn("查询商品 {} 基础信息失败（可忽略）", productId, e);
        }

        // 销售时间序列
        String salesSql = "SELECT date, " +
                "SUM(sales) AS total_sales, " +
                "SUM(quantity) AS total_quantity, " +
                "AVG(price) AS avg_price, " +
                "AVG(`rank`) AS avg_rank, " +
                "AVG(rating) AS avg_rating, " +
                "SUM(review_count) AS total_reviews " +
                "FROM product_sales " +
                "WHERE product_id = ? AND date >= ? AND date <= ? " +
                "GROUP BY date " +
                "ORDER BY date ASC";

        List<Map<String, Object>> salesData = jdbcTemplate.query(salesSql, (rs, rowNum) -> mapSalesRow(rs),
                productId, startDate, endDate);

        rawData.put("product_id", productId);
        rawData.put("sales_data", salesData);
        rawData.put("time_range", Map.of(
                "start_date", startDate.format(DATE_FMT),
                "end_date", endDate.format(DATE_FMT)
        ));

        return rawData;
    }

    private Map<String, Object> mapSalesRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new HashMap<>();
        row.put("date", rs.getDate("date").toLocalDate().format(DATE_FMT));
        
        // 处理可能为 NULL 的字段
        java.math.BigDecimal sales = rs.getBigDecimal("total_sales");
        row.put("sales", sales != null ? sales : java.math.BigDecimal.ZERO);
        
        row.put("quantity", rs.getInt("total_quantity"));
        
        java.math.BigDecimal price = rs.getBigDecimal("avg_price");
        row.put("price", price != null ? price : java.math.BigDecimal.ZERO);
        
        // rank 和 rating 可能为 NULL
        Object rank = rs.getObject("avg_rank");
        row.put("rank", rank);
        
        Object rating = rs.getObject("avg_rating");
        row.put("rating", rating);
        
        row.put("review_count", rs.getInt("total_reviews"));
        return row;
    }

    /**
     * 构建趋势分析专用的提示词
     */
    private String buildTrendPrompt(String productId, Map<String, Object> rawData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的电商数据分析师，现在需要对一个商品的最近30天销售趋势进行深入分析。\n\n");

        prompt.append("【商品信息】\n");
        Map<String, Object> info = safeCastMap(rawData.get("product_info"));
        if (info != null && !info.isEmpty()) {
            prompt.append("商品ID: ").append(info.getOrDefault("product_id", productId)).append("\n");
            prompt.append("商品名称: ").append(info.getOrDefault("product_name", "未知")).append("\n");
            prompt.append("品牌: ").append(info.getOrDefault("brand", "未知")).append("\n");
            prompt.append("类目: ").append(info.getOrDefault("category", "未知")).append("\n");
            prompt.append("站点: ").append(info.getOrDefault("marketplace", "未知")).append("\n");
            prompt.append("平台: ").append(info.getOrDefault("platform", "amazon")).append("\n");
        } else {
            prompt.append("商品ID: ").append(productId).append("\n");
        }
        prompt.append("\n");

        prompt.append("【时间范围】\n");
        Map<String, Object> timeRange = safeCastMap(rawData.get("time_range"));
        if (timeRange != null) {
            prompt.append("开始日期: ").append(timeRange.get("start_date")).append("\n");
            prompt.append("结束日期: ").append(timeRange.get("end_date")).append("\n");
        }
        prompt.append("\n");

        prompt.append("【销售数据】\n");
        prompt.append("下面是该商品按天汇总的销售数据（包含日期、销售额、销量、价格、排名、评分、评论数等字段），JSON 格式如下：\n");
        prompt.append(JSON.toJSONString(rawData.get("sales_data"))).append("\n\n");

        prompt.append("【分析要求】\n");
        prompt.append("1. 概括最近30天的整体销售趋势（例如：稳步上升、波动较大、持续下滑等）。\n");
        prompt.append("2. 标出明显的拐点或异常日期，并分析可能的原因（可以结合价格变化、排名变化、评分/评论情况进行推测）。\n");
        prompt.append("3. 对未来一周的销售走势做出合理预测，并说明预测依据。\n");
        prompt.append("4. 给出3-5条具体的运营优化建议（例如：是否需要调整价格、优化广告、改善评论等）。\n");
        prompt.append("5. 请用结构化的方式回答，包含【核心洞察】、【关键发现】、【趋势预测】、【运营建议】四个部分。\n");

        return prompt.toString();
    }

    /**
     * 简单解析 AI 响应，将其拆分为几个部分，方便落库和前端/BI 使用
     */
    private TrendAiResult parseAiResponse(String aiResponse) {
        TrendAiResult result = new TrendAiResult();

        if (aiResponse == null || aiResponse.isEmpty()) {
            result.setInsights("AI 未返回任何内容");
            result.setTrendPrediction("");
            result.setConfidence(0.5);
            result.setKeyFindings(Collections.emptyList());
            result.setRecommendations(Collections.emptyList());
            return result;
        }

        // 直接整体作为 insights
        result.setInsights(aiResponse.trim());

        // 简单根据关键字粗略提取“趋势预测”部分
        String[] paragraphs = aiResponse.split("\n\n");
        String prediction = "";
        List<String> keyFindings = new ArrayList<>();
        for (String p : paragraphs) {
            String trimmed = p.trim();
            if (trimmed.contains("趋势预测") || trimmed.toLowerCase().contains("forecast")) {
                prediction = trimmed;
            } else if (trimmed.length() > 20 && trimmed.length() < 300) {
                keyFindings.add(trimmed);
            }
        }
        if (prediction.isEmpty()) {
            prediction = "AI 未给出明确的趋势预测，请参考完整分析文本。";
        }
        result.setTrendPrediction(prediction);

        // 建议：按句号/问号拆分，包含“建议/可以/应当”的句子
        List<String> recommendations = new ArrayList<>();
        String[] sentences = aiResponse.split("[。！？!?\n]");
        for (String s : sentences) {
            String t = s.trim();
            if (t.length() < 8) {
                continue;
            }
            if (t.contains("建议") || t.contains("可以") || t.contains("应当") || t.contains("建议考虑")) {
                recommendations.add(t);
            }
        }

        if (keyFindings.isEmpty()) {
            keyFindings.add("请参考完整 AI 分析文本获取更多细节。");
        }
        if (recommendations.isEmpty()) {
            recommendations.add("建议持续跟踪该商品的销售趋势，并结合价格、排名和评论变化进行综合判断。");
        }

        result.setKeyFindings(keyFindings);
        result.setRecommendations(recommendations);
        result.setConfidence(0.85);

        return result;
    }

    /**
     * 将分析结果写入 data_analysis_result 表
     */
    private void saveResultToDb(Long userId,
                                String productId,
                                String queryType,
                                String analysisDimension,
                                String timeRange,
                                LocalDate startDate,
                                LocalDate endDate,
                                TrendAiResult aiResult,
                                Map<String, Object> rawData) {
        String queryId = UUID.randomUUID().toString();

        // 在 raw_data 中补充 productId，方便后续通过 JSON 查询
        rawData.put("query_product_id", productId);

        String sql = "INSERT INTO data_analysis_result (" +
                "user_id, query_id, query_type, analysis_dimension, time_range, " +
                "start_date, end_date, insights, key_findings, recommendations, " +
                "trend_prediction, confidence, raw_data" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            // 准备参数
            String keyFindingsJson = aiResult.getKeyFindings() != null ? JSON.toJSONString(aiResult.getKeyFindings()) : "[]";
            String recommendationsJson = aiResult.getRecommendations() != null ? JSON.toJSONString(aiResult.getRecommendations()) : "[]";
            String rawDataJson = JSON.toJSONString(rawData);
            
            log.debug("准备插入数据: queryId={}, insights长度={}, keyFindingsJson长度={}, recommendationsJson长度={}, rawDataJson长度={}", 
                    queryId,
                    aiResult.getInsights() != null ? aiResult.getInsights().length() : 0,
                    keyFindingsJson.length(),
                    recommendationsJson.length(),
                    rawDataJson.length());

            int rowsAffected = jdbcTemplate.update(sql,
                    userId,
                    queryId,
                    queryType,
                    analysisDimension,
                    timeRange,
                    startDate,
                    endDate,
                    aiResult.getInsights(),
                    keyFindingsJson,
                    recommendationsJson,
                    aiResult.getTrendPrediction(),
                    aiResult.getConfidence(),
                    rawDataJson);
            
            log.info("数据插入成功: queryId={}, 影响行数={}", queryId, rowsAffected);
        } catch (Exception e) {
            log.error("SQL 插入失败: queryId={}, productId={}, SQL={}", queryId, productId, sql, e);
            throw e;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> safeCastMap(Object obj) {
        if (obj instanceof Map) {
            return (Map<String, Object>) obj;
        }
        return null;
    }

    /**
     * 内部使用的 AI 结果结构
     */
    @Data
    public static class TrendAiResult {
        private String insights;
        private String trendPrediction;
        private List<String> keyFindings;
        private List<String> recommendations;
        private double confidence;
    }
}

