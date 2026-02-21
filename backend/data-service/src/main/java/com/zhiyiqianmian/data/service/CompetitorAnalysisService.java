package com.zhiyiqianmian.data.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.dto.CompetitorAnalysisDTO;
import com.zhiyiqianmian.data.entity.CompetitorData;
import com.zhiyiqianmian.data.mapper.CompetitorDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 竞品分析服务 - 核心服务层
 */
@Slf4j
@Service
public class CompetitorAnalysisService {

    @Autowired
    private CompetitorDataMapper competitorDataMapper;

    /**
     * 获取竞品分析
     */
    public CompetitorAnalysisDTO getCompetitorAnalysis(String category, String targetMarket) {
        LambdaQueryWrapper<CompetitorData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompetitorData::getCategory, category)
                .orderByAsc(CompetitorData::getSalesRank);

        if (StringUtils.hasText(targetMarket)) {
            wrapper.eq(CompetitorData::getMarket, targetMarket);
        }

        List<CompetitorData> dataList = competitorDataMapper.selectList(wrapper);

        CompetitorAnalysisDTO dto = new CompetitorAnalysisDTO();
        dto.setCategory(category);
        dto.setTargetMarket(targetMarket);

        // 构建竞品信息
        List<CompetitorAnalysisDTO.CompetitorInfo> competitors = dataList.stream()
                .map(data -> {
                    CompetitorAnalysisDTO.CompetitorInfo info = new CompetitorAnalysisDTO.CompetitorInfo();
                    info.setName(data.getCompetitorName());
                    info.setRanking(data.getSalesRank() != null ? data.getSalesRank() : 0);
                    info.setScore(data.getRating() != null ? data.getRating().doubleValue() : 0.0);

                    // 解析关键词策略
                    try {
                        if (data.getKeywordStrategy() != null) {
                            Map<String, Object> strategyMap = JSON.parseObject(data.getKeywordStrategy(), Map.class);
                            info.setKeywords(strategyMap);
                            info.setStrategy(strategyMap);
                        }
                    } catch (Exception e) {
                        // 忽略解析错误
                    }

                    return info;
                })
                .collect(Collectors.toList());

        dto.setCompetitors(competitors);

        // 构建对比数据
        Map<String, Object> comparison = new HashMap<>();
        if (!competitors.isEmpty()) {
            double avgScore = competitors.stream()
                    .mapToDouble(CompetitorAnalysisDTO.CompetitorInfo::getScore)
                    .average()
                    .orElse(0.0);
            comparison.put("averageScore", avgScore);
            comparison.put("topCompetitor", competitors.get(0).getName());
            comparison.put("competitorCount", competitors.size());
        }
        dto.setComparison(comparison);

        // 生成建议
        dto.setSuggestions(generateSuggestions(competitors));

        return dto;
    }

    /**
     * 生成竞品优化建议
     */
    private List<String> generateSuggestions(List<CompetitorAnalysisDTO.CompetitorInfo> competitors) {
        List<String> suggestions = new ArrayList<>();

        if (competitors.isEmpty()) {
            return suggestions;
        }

        // 分析关键词策略
        Set<String> commonKeywords = new HashSet<>();
        competitors.forEach(comp -> {
            if (comp.getKeywords() != null) {
                Object keywords = comp.getKeywords().get("title_keywords");
                if (keywords instanceof List) {
                    commonKeywords.addAll((List<String>) keywords);
                }
            }
        });

        if (!commonKeywords.isEmpty()) {
            suggestions.add("建议关注竞品常用关键词：" + String.join("、", commonKeywords.stream().limit(5).collect(Collectors.toList())));
        }

        // 分析排名策略
        if (competitors.size() > 1) {
            suggestions.add("当前有" + competitors.size() + "个主要竞品，建议分析排名靠前的竞品策略");
        }

        return suggestions;
    }

    /**
     * 获取竞品对比
     */
    public Map<String, Object> getCompetitorComparison(String category, List<String> competitorNames) {
        LambdaQueryWrapper<CompetitorData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompetitorData::getCategory, category)
                .in(CompetitorData::getCompetitorName, competitorNames);

        List<CompetitorData> dataList = competitorDataMapper.selectList(wrapper);

        Map<String, Object> comparison = new HashMap<>();
        dataList.forEach(data -> {
            Map<String, Object> compData = new HashMap<>();
            compData.put("ranking", data.getSalesRank());
            compData.put("score", data.getRating());
            compData.put("priceMin", data.getPriceMin());
            compData.put("priceMax", data.getPriceMax());
            compData.put("reviewCount", data.getReviewCount());
            try {
                if (data.getKeywordStrategy() != null) {
                    Map<String, Object> strategy = JSON.parseObject(data.getKeywordStrategy(), Map.class);
                    compData.put("strategy", strategy);
                }
            } catch (Exception e) {
                // 忽略解析错误
            }
            comparison.put(data.getCompetitorName(), compData);
        });

        return comparison;
    }
}
