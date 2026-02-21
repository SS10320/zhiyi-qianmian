package com.zhiyiqianmian.data.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.dto.EffectStatisticsResponse;
import com.zhiyiqianmian.data.entity.EffectData;
import com.zhiyiqianmian.data.mapper.EffectDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 效果数据服务 - 核心服务层
 */
@Slf4j
@Service
public class EffectDataService {

    @Autowired
    private EffectDataMapper effectDataMapper;

    /**
     * 获取效果统计
     */
    public EffectStatisticsResponse getEffectStatistics(Long brandId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<EffectData> wrapper = new LambdaQueryWrapper<>();
        if (brandId != null) {
            wrapper.eq(EffectData::getBrandId, brandId);
        }
        if (startDate != null) {
            wrapper.ge(EffectData::getDataDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(EffectData::getDataDate, endDate);
        }

        List<EffectData> effectDataList = effectDataMapper.selectList(wrapper);

        // 计算总转译次数
        int totalTranslations = effectDataList.stream()
                .mapToInt(e -> e.getTranslationCount() != null ? e.getTranslationCount() : 0)
                .sum();

        // 计算总转化率和平均转化率
        int totalConversions = effectDataList.stream()
                .mapToInt(e -> e.getConversionCount() != null ? e.getConversionCount() : 0)
                .sum();

        BigDecimal conversionRate = totalTranslations > 0 ?
                new BigDecimal(totalConversions)
                        .divide(new BigDecimal(totalTranslations), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 计算平均满意度
        BigDecimal satisfactionScore = effectDataList.stream()
                .filter(e -> e.getSatisfactionScore() != null)
                .map(EffectData::getSatisfactionScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int scoreCount = (int) effectDataList.stream()
                .filter(e -> e.getSatisfactionScore() != null)
                .count();

        if (scoreCount > 0) {
            satisfactionScore = satisfactionScore.divide(new BigDecimal(scoreCount), 2, RoundingMode.HALF_UP);
        }

        // 按战场统计
        Map<String, EffectStatisticsResponse.BattlefieldStats> battlefieldStats = effectDataList.stream()
                .filter(e -> e.getBattlefield() != null)
                .collect(Collectors.groupingBy(EffectData::getBattlefield))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            List<EffectData> data = entry.getValue();
                            int count = data.stream()
                                    .mapToInt(e -> e.getTranslationCount() != null ? e.getTranslationCount() : 0)
                                    .sum();
                            int conversions = data.stream()
                                    .mapToInt(e -> e.getConversionCount() != null ? e.getConversionCount() : 0)
                                    .sum();
                            BigDecimal rate = count > 0 ?
                                    new BigDecimal(conversions)
                                            .divide(new BigDecimal(count), 4, RoundingMode.HALF_UP)
                                    : BigDecimal.ZERO;

                            BigDecimal avgScore = data.stream()
                                    .filter(e -> e.getSatisfactionScore() != null)
                                    .map(EffectData::getSatisfactionScore)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                            int sc = (int) data.stream()
                                    .filter(e -> e.getSatisfactionScore() != null)
                                    .count();

                            if (sc > 0) {
                                avgScore = avgScore.divide(new BigDecimal(sc), 2, RoundingMode.HALF_UP);
                            }

                            EffectStatisticsResponse.BattlefieldStats stats = new EffectStatisticsResponse.BattlefieldStats();
                            stats.setCount(count);
                            stats.setConversionRate(rate);
                            stats.setSatisfactionScore(avgScore);
                            return stats;
                        }
                ));

        // 生成优化建议
        List<String> suggestions = generateSuggestions(battlefieldStats, conversionRate);

        // 构建趋势数据
        EffectStatisticsResponse.TrendData trendData = buildTrendData(effectDataList, startDate, endDate);

        EffectStatisticsResponse response = new EffectStatisticsResponse();
        response.setTotalTranslations(totalTranslations);
        response.setConversionRate(conversionRate);
        response.setSatisfactionScore(satisfactionScore);
        response.setBattlefieldStats(battlefieldStats);
        response.setSuggestions(suggestions);
        response.setTrendData(trendData);

        return response;
    }

    /**
     * 生成优化建议
     */
    private List<String> generateSuggestions(Map<String, EffectStatisticsResponse.BattlefieldStats> battlefieldStats, BigDecimal avgConversionRate) {
        List<String> suggestions = new ArrayList<>();

        // 找出转化率最高的战场
        battlefieldStats.entrySet().stream()
                .filter(e -> e.getValue().getConversionRate().compareTo(avgConversionRate) > 0)
                .max(Comparator.comparing(e -> e.getValue().getConversionRate()))
                .ifPresent(entry -> {
                    suggestions.add(String.format("%s战场转化率较高(%.2f%%)，建议增加该类型内容",
                            entry.getKey(), entry.getValue().getConversionRate().multiply(new BigDecimal("100")).doubleValue()));
                });

        // 找出转化率较低的战场
        battlefieldStats.entrySet().stream()
                .filter(e -> e.getValue().getConversionRate().compareTo(avgConversionRate) < 0)
                .min(Comparator.comparing(e -> e.getValue().getConversionRate()))
                .ifPresent(entry -> {
                    suggestions.add(String.format("%s战场转化率较低(%.2f%%)，建议优化关键词策略或转译质量",
                            entry.getKey(), entry.getValue().getConversionRate().multiply(new BigDecimal("100")).doubleValue()));
                });

        return suggestions;
    }

    /**
     * 构建趋势数据
     */
    private EffectStatisticsResponse.TrendData buildTrendData(List<EffectData> dataList, LocalDate startDate, LocalDate endDate) {
        EffectStatisticsResponse.TrendData trendData = new EffectStatisticsResponse.TrendData();

        // 按日期分组
        Map<LocalDate, List<EffectData>> byDate = dataList.stream()
                .collect(Collectors.groupingBy(EffectData::getDataDate));

        List<EffectStatisticsResponse.TrendPoint> conversionTrend = new ArrayList<>();
        List<EffectStatisticsResponse.TrendPoint> satisfactionTrend = new ArrayList<>();

        byDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    LocalDate date = entry.getKey();
                    List<EffectData> data = entry.getValue();

                    // 转化率趋势
                    int total = data.stream()
                            .mapToInt(e -> e.getTranslationCount() != null ? e.getTranslationCount() : 0)
                            .sum();
                    int conversions = data.stream()
                            .mapToInt(e -> e.getConversionCount() != null ? e.getConversionCount() : 0)
                            .sum();
                    BigDecimal rate = total > 0 ?
                            new BigDecimal(conversions).divide(new BigDecimal(total), 4, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    EffectStatisticsResponse.TrendPoint conversionPoint = new EffectStatisticsResponse.TrendPoint();
                    conversionPoint.setDate(date.toString());
                    conversionPoint.setValue(rate);
                    conversionTrend.add(conversionPoint);

                    // 满意度趋势
                    BigDecimal avgScore = data.stream()
                            .filter(e -> e.getSatisfactionScore() != null)
                            .map(EffectData::getSatisfactionScore)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    int sc = (int) data.stream()
                            .filter(e -> e.getSatisfactionScore() != null)
                            .count();

                    if (sc > 0) {
                        avgScore = avgScore.divide(new BigDecimal(sc), 2, RoundingMode.HALF_UP);
                    }

                    EffectStatisticsResponse.TrendPoint satisfactionPoint = new EffectStatisticsResponse.TrendPoint();
                    satisfactionPoint.setDate(date.toString());
                    satisfactionPoint.setValue(avgScore);
                    satisfactionTrend.add(satisfactionPoint);
                });

        trendData.setConversionTrend(conversionTrend);
        trendData.setSatisfactionTrend(satisfactionTrend);

        return trendData;
    }
}
