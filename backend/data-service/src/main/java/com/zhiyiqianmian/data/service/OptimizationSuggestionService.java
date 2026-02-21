package com.zhiyiqianmian.data.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.entity.OptimizationSuggestion;
import com.zhiyiqianmian.data.mapper.OptimizationSuggestionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 优化建议服务 - 核心服务层
 */
@Slf4j
@Service
public class OptimizationSuggestionService {

    @Autowired
    private OptimizationSuggestionMapper suggestionMapper;

    @Autowired
    private MarketDataService marketDataService;

    @Autowired
    private CompetitorDataService competitorDataService;

    @Autowired
    private EffectDataService effectDataService;

    /**
     * 生成市场优化建议
     */
    @Transactional
    public void generateMarketSuggestions(Long userId, Long brandId, String market, String category) {
        // 获取市场趋势
        var trends = marketDataService.getMarketTrends(market, category, 30);

        // 生成建议
        if (trends.getSummary() != null && trends.getSummary().getTopKeyword() != null) {
            OptimizationSuggestion suggestion = new OptimizationSuggestion();
            suggestion.setUserId(userId);
            suggestion.setBrandId(brandId);
            suggestion.setSuggestionType("market");
            suggestion.setSuggestionCategory("关键词优化");
            suggestion.setTitle("热门关键词建议");
            suggestion.setContent(String.format("建议使用热门关键词: %s，当前搜索量较高", trends.getSummary().getTopKeyword()));
            suggestion.setPriority(5);
            suggestion.setStatus(0);
            suggestion.setCreatedAt(LocalDateTime.now());
            suggestionMapper.insert(suggestion);
        }

        // 文化热点提醒
        if (!trends.getCulturalHotspots().isEmpty()) {
            trends.getCulturalHotspots().forEach(hotspot -> {
                if ("高".equals(hotspot.getImpactLevel())) {
                    OptimizationSuggestion suggestion = new OptimizationSuggestion();
                    suggestion.setUserId(userId);
                    suggestion.setBrandId(brandId);
                    suggestion.setSuggestionType("market");
                    suggestion.setSuggestionCategory("文化热点");
                    suggestion.setTitle("文化热点提醒: " + hotspot.getTitle());
                    suggestion.setContent(hotspot.getContent() + "，建议关注相关关键词: " + String.join(", ", hotspot.getRelatedKeywords()));
                    suggestion.setPriority(8);
                    suggestion.setStatus(0);
                    suggestion.setCreatedAt(LocalDateTime.now());
                    suggestionMapper.insert(suggestion);
                }
            });
        }
    }

    /**
     * 生成竞品优化建议
     */
    @Transactional
    public void generateCompetitorSuggestions(Long userId, Long brandId, String category, String market) {
        var analysis = competitorDataService.getCompetitorAnalysis(category, market);

        // 基于竞品分析生成建议
        analysis.getSuggestions().forEach(suggestionText -> {
            OptimizationSuggestion suggestion = new OptimizationSuggestion();
            suggestion.setUserId(userId);
            suggestion.setBrandId(brandId);
            suggestion.setSuggestionType("competitor");
            suggestion.setSuggestionCategory("竞品分析");
            suggestion.setTitle("竞品优化建议");
            suggestion.setContent(suggestionText);
            suggestion.setPriority(6);
            suggestion.setStatus(0);
            suggestion.setCreatedAt(LocalDateTime.now());
            suggestionMapper.insert(suggestion);
        });
    }

    /**
     * 生成效果优化建议
     */
    @Transactional
    public void generateEffectSuggestions(Long userId, Long brandId) {
        var statistics = effectDataService.getEffectStatistics(brandId, null, null);

        // 基于效果统计生成建议
        statistics.getSuggestions().forEach(suggestionText -> {
            OptimizationSuggestion suggestion = new OptimizationSuggestion();
            suggestion.setUserId(userId);
            suggestion.setBrandId(brandId);
            suggestion.setSuggestionType("effect");
            suggestion.setSuggestionCategory("效果优化");
            suggestion.setTitle("效果优化建议");
            suggestion.setContent(suggestionText);
            suggestion.setPriority(7);
            suggestion.setStatus(0);
            suggestion.setCreatedAt(LocalDateTime.now());
            suggestionMapper.insert(suggestion);
        });
    }

    /**
     * 获取用户的优化建议列表
     */
    public List<OptimizationSuggestion> getUserSuggestions(Long userId, Long brandId, String suggestionType, Integer status) {
        LambdaQueryWrapper<OptimizationSuggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OptimizationSuggestion::getUserId, userId);
        if (brandId != null) {
            wrapper.eq(OptimizationSuggestion::getBrandId, brandId);
        }
        if (suggestionType != null) {
            wrapper.eq(OptimizationSuggestion::getSuggestionType, suggestionType);
        }
        if (status != null) {
            wrapper.eq(OptimizationSuggestion::getStatus, status);
        }
        wrapper.orderByDesc(OptimizationSuggestion::getPriority)
                .orderByDesc(OptimizationSuggestion::getCreatedAt);

        return suggestionMapper.selectList(wrapper);
    }

    /**
     * 标记建议为已读
     */
    @Transactional
    public void markAsRead(Long suggestionId) {
        OptimizationSuggestion suggestion = suggestionMapper.selectById(suggestionId);
        if (suggestion != null) {
            suggestion.setStatus(1);
            suggestion.setReadAt(LocalDateTime.now());
            suggestionMapper.updateById(suggestion);
        }
    }

    /**
     * 标记建议为已采纳
     */
    @Transactional
    public void markAsAdopted(Long suggestionId) {
        OptimizationSuggestion suggestion = suggestionMapper.selectById(suggestionId);
        if (suggestion != null) {
            suggestion.setStatus(2);
            suggestionMapper.updateById(suggestion);
        }
    }
}
