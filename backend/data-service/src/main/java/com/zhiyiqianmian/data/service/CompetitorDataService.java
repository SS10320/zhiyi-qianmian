package com.zhiyiqianmian.data.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.dto.CompetitorAnalysisResponse;
import com.zhiyiqianmian.data.entity.CompetitorData;
import com.zhiyiqianmian.data.mapper.CompetitorDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 竞品数据服务 - 核心服务层
 */
@Slf4j
@Service
public class CompetitorDataService {

    @Autowired
    private CompetitorDataMapper competitorDataMapper;

    /**
     * 获取竞品分析
     */
    public CompetitorAnalysisResponse getCompetitorAnalysis(String category, String market) {
        LambdaQueryWrapper<CompetitorData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompetitorData::getCategory, category);
        if (StringUtils.hasText(market)) {
            wrapper.eq(CompetitorData::getMarket, market);
        }
        wrapper.orderByAsc(CompetitorData::getSalesRank);

        List<CompetitorData> competitors = competitorDataMapper.selectList(wrapper);

        // 构建竞品信息
        List<CompetitorAnalysisResponse.CompetitorInfo> competitorInfos = competitors.stream()
                .map(c -> {
                    CompetitorAnalysisResponse.CompetitorInfo info = new CompetitorAnalysisResponse.CompetitorInfo();
                    info.setName(c.getCompetitorName());
                    info.setPriceRange(formatPriceRange(c.getPriceMin(), c.getPriceMax()));
                    info.setRating(c.getRating());
                    info.setReviewCount(c.getReviewCount());
                    info.setBattlefieldType(c.getBattlefieldType());
                    info.setSalesRank(c.getSalesRank());

                    // 解析关键词策略
                    if (StringUtils.hasText(c.getKeywordStrategy())) {
                        try {
                            List<String> keywords = JSON.parseArray(c.getKeywordStrategy(), String.class);
                            info.setKeywords(keywords);
                        } catch (Exception e) {
                            log.warn("解析关键词策略失败: {}", c.getKeywordStrategy());
                            info.setKeywords(new ArrayList<>());
                        }
                    } else {
                        info.setKeywords(new ArrayList<>());
                    }

                    return info;
                })
                .collect(Collectors.toList());

        // 生成优化建议
        List<String> suggestions = generateSuggestions(competitors);

        // 构建对比汇总
        CompetitorAnalysisResponse.ComparisonSummary summary = new CompetitorAnalysisResponse.ComparisonSummary();
        if (!competitors.isEmpty()) {
            // 计算平均价格
            BigDecimal avgPrice = competitors.stream()
                    .filter(c -> c.getPriceMin() != null && c.getPriceMax() != null)
                    .map(c -> c.getPriceMin().add(c.getPriceMax()).divide(new BigDecimal("2")))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(competitors.size()), 2, BigDecimal.ROUND_HALF_UP);
            summary.setAveragePrice(avgPrice);

            // 计算平均评分
            BigDecimal avgRating = competitors.stream()
                    .filter(c -> c.getRating() != null)
                    .map(CompetitorData::getRating)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(competitors.size()), 2, BigDecimal.ROUND_HALF_UP);
            summary.setAverageRating(avgRating);

            // 提取关键词
            Set<String> allKeywords = new HashSet<>();
            Map<String, Integer> keywordCount = new HashMap<>();
            competitors.forEach(c -> {
                if (StringUtils.hasText(c.getKeywordStrategy())) {
                    try {
                        List<String> keywords = JSON.parseArray(c.getKeywordStrategy(), String.class);
                        keywords.forEach(k -> {
                            allKeywords.add(k);
                            keywordCount.put(k, keywordCount.getOrDefault(k, 0) + 1);
                        });
                    } catch (Exception e) {
                        // 忽略解析错误
                    }
                }
            });

            // 找出共同关键词（出现次数>=2）
            List<String> commonKeywords = keywordCount.entrySet().stream()
                    .filter(e -> e.getValue() >= 2)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            // 找出独特关键词（出现次数=1）
            List<String> uniqueKeywords = keywordCount.entrySet().stream()
                    .filter(e -> e.getValue() == 1)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            summary.setCommonKeywords(commonKeywords);
            summary.setUniqueKeywords(uniqueKeywords);
        }

        CompetitorAnalysisResponse response = new CompetitorAnalysisResponse();
        response.setCompetitors(competitorInfos);
        response.setSuggestions(suggestions);
        response.setSummary(summary);

        return response;
    }

    /**
     * 格式化价格区间
     */
    private String formatPriceRange(BigDecimal min, BigDecimal max) {
        if (min == null || max == null) {
            return "N/A";
        }
        return "$" + min + "-$" + max;
    }

    /**
     * 生成优化建议
     */
    private List<String> generateSuggestions(List<CompetitorData> competitors) {
        List<String> suggestions = new ArrayList<>();

        if (competitors.isEmpty()) {
            return suggestions;
        }

        // 分析关键词策略
        Set<String> allKeywords = new HashSet<>();
        competitors.forEach(c -> {
            if (StringUtils.hasText(c.getKeywordStrategy())) {
                try {
                    List<String> keywords = JSON.parseArray(c.getKeywordStrategy(), String.class);
                    allKeywords.addAll(keywords);
                } catch (Exception e) {
                    // 忽略
                }
            }
        });

        if (!allKeywords.isEmpty()) {
            suggestions.add("建议关注以下热门关键词: " + String.join(", ", allKeywords.stream().limit(5).collect(Collectors.toList())));
        }

        // 价格建议
        BigDecimal avgPrice = competitors.stream()
                .filter(c -> c.getPriceMin() != null && c.getPriceMax() != null)
                .map(c -> c.getPriceMin().add(c.getPriceMax()).divide(new BigDecimal("2")))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(competitors.size()), 2, BigDecimal.ROUND_HALF_UP);

        if (avgPrice.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal suggestedMin = avgPrice.multiply(new BigDecimal("0.9"));
            BigDecimal suggestedMax = avgPrice.multiply(new BigDecimal("1.1"));
            suggestions.add(String.format("基于竞品分析，建议价格区间: $%.2f-$%.2f", suggestedMin, suggestedMax));
        }

        return suggestions;
    }
}
