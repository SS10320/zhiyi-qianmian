package com.zhiyiqianmian.data.service;

import com.zhiyiqianmian.data.dto.VisualizationDataResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 可视化服务 - 核心服务层
 * 生成前端图表所需的数据格式
 */
@Slf4j
@Service
public class VisualizationService {

    @Autowired
    private MarketDataService marketDataService;

    @Autowired
    private CompetitorDataService competitorDataService;

    @Autowired
    private EffectDataService effectDataService;

    /**
     * 获取仪表盘数据
     */
    public VisualizationDataResponse getDashboardData(Long userId, Long brandId) {
        VisualizationDataResponse response = new VisualizationDataResponse();

        // 构建仪表盘数据
        VisualizationDataResponse.DashboardData dashboard = new VisualizationDataResponse.DashboardData();
        Map<String, Object> marketMetrics = new HashMap<>();
        Map<String, Object> competitorMetrics = new HashMap<>();
        Map<String, Object> effectMetrics = new HashMap<>();

        // 市场指标（示例）
        marketMetrics.put("totalKeywords", 100);
        marketMetrics.put("trendingKeywords", 15);
        marketMetrics.put("hotSpots", 3);

        // 竞品指标（示例）
        competitorMetrics.put("totalCompetitors", 10);
        competitorMetrics.put("avgRating", 4.3);
        competitorMetrics.put("avgPrice", 65.5);

        // 效果指标（示例）
        effectMetrics.put("totalTranslations", 1000);
        effectMetrics.put("conversionRate", 0.15);
        effectMetrics.put("satisfactionScore", 4.2);

        dashboard.setMarketMetrics(marketMetrics);
        dashboard.setCompetitorMetrics(competitorMetrics);
        dashboard.setEffectMetrics(effectMetrics);
        response.setDashboard(dashboard);

        // 构建图表数据
        List<VisualizationDataResponse.ChartData> charts = new ArrayList<>();

        // 市场趋势折线图
        VisualizationDataResponse.ChartData trendChart = new VisualizationDataResponse.ChartData();
        trendChart.setChartType("line");
        trendChart.setTitle("市场趋势");
        trendChart.setLabels(Arrays.asList("1月", "2月", "3月", "4月", "5月"));
        VisualizationDataResponse.Dataset trendDataset = new VisualizationDataResponse.Dataset();
        trendDataset.setLabel("搜索量");
        trendDataset.setData(Arrays.asList(1000, 1200, 1100, 1300, 1500));
        trendDataset.setBorderColor("#409EFF");
        trendChart.setDatasets(Arrays.asList(trendDataset));
        charts.add(trendChart);

        // 战场转化率饼图
        VisualizationDataResponse.ChartData battlefieldChart = new VisualizationDataResponse.ChartData();
        battlefieldChart.setChartType("pie");
        battlefieldChart.setTitle("战场转化率分布");
        battlefieldChart.setLabels(Arrays.asList("高感知身份型", "专业信任型", "场景生活型", "合规敏感型"));
        VisualizationDataResponse.Dataset battlefieldDataset = new VisualizationDataResponse.Dataset();
        battlefieldDataset.setLabel("转化率");
        battlefieldDataset.setData(Arrays.asList(0.18, 0.12, 0.15, 0.14));
        battlefieldDataset.setBackgroundColor(Arrays.asList("#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0"));
        battlefieldChart.setDatasets(Arrays.asList(battlefieldDataset));
        charts.add(battlefieldChart);

        response.setCharts(charts);

        return response;
    }

    /**
     * 获取市场趋势图表数据
     */
    public VisualizationDataResponse.ChartData getMarketTrendChart(String market, String category, Integer days) {
        var trends = marketDataService.getMarketTrends(market, category, days);

        VisualizationDataResponse.ChartData chart = new VisualizationDataResponse.ChartData();
        chart.setChartType("line");
        chart.setTitle("市场趋势");

        List<String> labels = new ArrayList<>();
        List<Object> data = new ArrayList<>();

        trends.getTrends().forEach(trend -> {
            labels.add(trend.getDate());
            data.add(trend.getSearchVolume());
        });

        chart.setLabels(labels);
        VisualizationDataResponse.Dataset dataset = new VisualizationDataResponse.Dataset();
        dataset.setLabel("搜索量");
        dataset.setData(data);
        dataset.setBorderColor("#409EFF");
        dataset.setBackgroundColor(Arrays.asList("rgba(64, 158, 255, 0.1)"));
        chart.setDatasets(Arrays.asList(dataset));

        return chart;
    }

    /**
     * 获取竞品对比雷达图数据
     */
    public VisualizationDataResponse.ChartData getCompetitorRadarChart(String category, String market) {
        var analysis = competitorDataService.getCompetitorAnalysis(category, market);

        VisualizationDataResponse.ChartData chart = new VisualizationDataResponse.ChartData();
        chart.setChartType("radar");
        chart.setTitle("竞品综合对比");

        List<String> labels = Arrays.asList("价格", "评分", "评论数", "关键词覆盖", "销售排名");
        chart.setLabels(labels);

        List<VisualizationDataResponse.Dataset> datasets = new ArrayList<>();

        analysis.getCompetitors().forEach(competitor -> {
            VisualizationDataResponse.Dataset dataset = new VisualizationDataResponse.Dataset();
            dataset.setLabel(competitor.getName());

            // 归一化数据（示例）
            List<Object> data = Arrays.asList(
                    0.8, // 价格（归一化）
                    competitor.getRating().doubleValue() / 5.0, // 评分
                    Math.min(competitor.getReviewCount() / 1000.0, 1.0), // 评论数
                    0.7, // 关键词覆盖
                    competitor.getSalesRank() != null ? Math.max(0, 1.0 - competitor.getSalesRank() / 100.0) : 0.5 // 销售排名
            );
            dataset.setData(data);
            datasets.add(dataset);
        });

        chart.setDatasets(datasets);

        return chart;
    }
}
