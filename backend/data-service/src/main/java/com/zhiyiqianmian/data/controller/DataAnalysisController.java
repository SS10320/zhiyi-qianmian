package com.zhiyiqianmian.data.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.data.dto.*;
import com.zhiyiqianmian.data.entity.OptimizationSuggestion;
import com.zhiyiqianmian.data.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 数据分析控制器 - 核心服务层
 */
@Slf4j
@RestController
@RequestMapping("/data")
public class DataAnalysisController {

    @Autowired
    private MarketDataService marketDataService;

    @Autowired
    private CompetitorDataService competitorDataService;

    @Autowired
    private EffectDataService effectDataService;

    @Autowired
    private OptimizationSuggestionService suggestionService;

    @Autowired
    private VisualizationService visualizationService;

    // ========== 市场数据接口 ==========

    /**
     * 获取市场趋势
     */
    @GetMapping("/market/trends")
    public Result<MarketTrendResponse> getMarketTrends(
            @RequestParam String market,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "30") Integer days) {
        log.info("获取市场趋势: market={}, category={}, days={}", market, category, days);
        MarketTrendResponse response = marketDataService.getMarketTrends(market, category, days);
        return Result.success(response);
    }

    /**
     * 获取热门关键词
     */
    @GetMapping("/market/keywords")
    public Result<List<String>> getHotKeywords(
            @RequestParam String market,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        log.info("获取热门关键词: market={}, category={}, limit={}", market, category, limit);
        List<String> keywords = marketDataService.getHotKeywords(market, category, limit);
        return Result.success(keywords);
    }

    // ========== 竞品数据接口 ==========

    /**
     * 获取竞品分析
     */
    @GetMapping("/competitor/analysis")
    public Result<CompetitorAnalysisResponse> getCompetitorAnalysis(
            @RequestParam String category,
            @RequestParam(required = false) String market) {
        log.info("获取竞品分析: category={}, market={}", category, market);
        CompetitorAnalysisResponse response = competitorDataService.getCompetitorAnalysis(category, market);
        return Result.success(response);
    }

    // ========== 效果数据接口 ==========

    /**
     * 获取效果统计
     */
    @GetMapping("/effect/statistics")
    public Result<EffectStatisticsResponse> getEffectStatistics(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("获取效果统计: brandId={}, startDate={}, endDate={}", brandId, startDate, endDate);
        EffectStatisticsResponse response = effectDataService.getEffectStatistics(brandId, startDate, endDate);
        return Result.success(response);
    }

    // ========== 可视化数据接口 ==========

    /**
     * 获取仪表盘数据
     */
    @GetMapping("/visualization/dashboard")
    public Result<VisualizationDataResponse> getDashboardData(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(required = false) Long brandId) {
        Long userId = Long.parseLong(userIdStr);
        log.info("获取仪表盘数据: userId={}, brandId={}", userId, brandId);
        VisualizationDataResponse response = visualizationService.getDashboardData(userId, brandId);
        return Result.success(response);
    }

    /**
     * 获取市场趋势图表
     */
    @GetMapping("/visualization/market-trend")
    public Result<VisualizationDataResponse.ChartData> getMarketTrendChart(
            @RequestParam String market,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "30") Integer days) {
        VisualizationDataResponse.ChartData chart = visualizationService.getMarketTrendChart(market, category, days);
        return Result.success(chart);
    }

    /**
     * 获取竞品对比雷达图
     */
    @GetMapping("/visualization/competitor-radar")
    public Result<VisualizationDataResponse.ChartData> getCompetitorRadarChart(
            @RequestParam String category,
            @RequestParam(required = false) String market) {
        VisualizationDataResponse.ChartData chart = visualizationService.getCompetitorRadarChart(category, market);
        return Result.success(chart);
    }

    // ========== 优化建议接口 ==========

    /**
     * 获取优化建议列表
     */
    @GetMapping("/suggestions")
    public Result<List<OptimizationSuggestion>> getSuggestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String suggestionType,
            @RequestParam(required = false) Integer status) {
        Long userId = Long.parseLong(userIdStr);
        log.info("获取优化建议: userId={}, brandId={}, type={}, status={}", userId, brandId, suggestionType, status);
        List<OptimizationSuggestion> suggestions = suggestionService.getUserSuggestions(userId, brandId, suggestionType, status);
        return Result.success(suggestions);
    }

    /**
     * 生成市场优化建议
     */
    @PostMapping("/suggestions/market/generate")
    public Result<?> generateMarketSuggestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam Long brandId,
            @RequestParam String market,
            @RequestParam(required = false) String category) {
        Long userId = Long.parseLong(userIdStr);
        log.info("生成市场优化建议: userId={}, brandId={}, market={}, category={}", userId, brandId, market, category);
        suggestionService.generateMarketSuggestions(userId, brandId, market, category);
        return Result.success("市场优化建议已生成");
    }

    /**
     * 生成竞品优化建议
     */
    @PostMapping("/suggestions/competitor/generate")
    public Result<?> generateCompetitorSuggestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam Long brandId,
            @RequestParam String category,
            @RequestParam(required = false) String market) {
        Long userId = Long.parseLong(userIdStr);
        log.info("生成竞品优化建议: userId={}, brandId={}, category={}, market={}", userId, brandId, category, market);
        suggestionService.generateCompetitorSuggestions(userId, brandId, category, market);
        return Result.success("竞品优化建议已生成");
    }

    /**
     * 生成效果优化建议
     */
    @PostMapping("/suggestions/effect/generate")
    public Result<?> generateEffectSuggestions(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam Long brandId) {
        Long userId = Long.parseLong(userIdStr);
        log.info("生成效果优化建议: userId={}, brandId={}", userId, brandId);
        suggestionService.generateEffectSuggestions(userId, brandId);
        return Result.success("效果优化建议已生成");
    }

    /**
     * 标记建议为已读
     */
    @PutMapping("/suggestions/{id}/read")
    public Result<?> markSuggestionAsRead(@PathVariable Long id) {
        suggestionService.markAsRead(id);
        return Result.success();
    }

    /**
     * 标记建议为已采纳
     */
    @PutMapping("/suggestions/{id}/adopt")
    public Result<?> markSuggestionAsAdopted(@PathVariable Long id) {
        suggestionService.markAsAdopted(id);
        return Result.success();
    }
}
