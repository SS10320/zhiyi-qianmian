package com.zhiyiqianmian.data.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.dto.EffectStatisticsDTO;
import com.zhiyiqianmian.data.entity.EffectData;
import com.zhiyiqianmian.data.mapper.EffectDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 效果分析服务 - 核心服务层
 */
@Slf4j
@Service
public class EffectAnalysisService {

    @Autowired
    private EffectDataMapper effectDataMapper;

    /**
     * 获取效果统计
     */
    public EffectStatisticsDTO getEffectStatistics(Long brandId, String battlefieldType, Integer days) {
        if (days == null || days <= 0) {
            days = 30;
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        LambdaQueryWrapper<EffectData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EffectData::getBrandId, brandId)
                .ge(EffectData::getDataDate, startDate)
                .le(EffectData::getDataDate, endDate)
                .orderByAsc(EffectData::getDataDate);

        if (StringUtils.hasText(battlefieldType)) {
            wrapper.eq(EffectData::getBattlefield, battlefieldType);
        }

        List<EffectData> dataList = effectDataMapper.selectList(wrapper);

        EffectStatisticsDTO dto = new EffectStatisticsDTO();
        dto.setBrandId(brandId);
        dto.setBattlefieldType(battlefieldType);

        // 构建整体统计
        Map<String, Object> overallStats = new HashMap<>();
        if (!dataList.isEmpty()) {
            double avgConversion = dataList.stream()
                    .filter(d -> d.getConversionRate() != null)
                    .mapToDouble(d -> d.getConversionRate().doubleValue())
                    .average()
                    .orElse(0.0);
            overallStats.put("averageConversion", avgConversion);
            overallStats.put("totalRecords", dataList.size());
            overallStats.put("totalTranslationCount", dataList.stream().mapToInt(d -> d.getTranslationCount() != null ? d.getTranslationCount() : 0).sum());
            overallStats.put("totalConversionCount", dataList.stream().mapToInt(d -> d.getConversionCount() != null ? d.getConversionCount() : 0).sum());
        }
        dto.setOverallStats(overallStats);

        // 构建指标数据
        List<EffectStatisticsDTO.MetricData> metrics = new ArrayList<>();
        
        // 转化率指标
        if (!dataList.isEmpty()) {
            EffectStatisticsDTO.MetricData conversionMetric = new EffectStatisticsDTO.MetricData();
            conversionMetric.setMetricType("conversion");
            double avgConversion = dataList.stream()
                    .filter(d -> d.getConversionRate() != null)
                    .mapToDouble(d -> d.getConversionRate().doubleValue())
                    .average()
                    .orElse(0.0);
            conversionMetric.setValue(avgConversion);
            conversionMetric.setTrend("stable");
            metrics.add(conversionMetric);
        }
        
        // 满意度指标
        if (!dataList.isEmpty()) {
            EffectStatisticsDTO.MetricData satisfactionMetric = new EffectStatisticsDTO.MetricData();
            satisfactionMetric.setMetricType("satisfaction");
            double avgSatisfaction = dataList.stream()
                    .filter(d -> d.getSatisfactionScore() != null)
                    .mapToDouble(d -> d.getSatisfactionScore().doubleValue())
                    .average()
                    .orElse(0.0);
            satisfactionMetric.setValue(avgSatisfaction);
            satisfactionMetric.setTrend("stable");
            metrics.add(satisfactionMetric);
        }
        
        dto.setMetrics(metrics);

        // 构建趋势数据
        Map<String, List<EffectData>> groupedByDate = dataList.stream()
                .filter(d -> d.getDataDate() != null)
                .collect(Collectors.groupingBy(d -> d.getDataDate().format(DateTimeFormatter.ISO_DATE)));

        List<EffectStatisticsDTO.TrendData> trends = groupedByDate.entrySet().stream()
                .map(entry -> {
                    EffectStatisticsDTO.TrendData trend = new EffectStatisticsDTO.TrendData();
                    trend.setDate(entry.getKey());
                    Map<String, Double> values = new HashMap<>();
                    entry.getValue().forEach(data -> {
                        if (data.getConversionRate() != null) {
                            values.put("conversion", data.getConversionRate().doubleValue());
                        }
                        if (data.getSatisfactionScore() != null) {
                            values.put("satisfaction", data.getSatisfactionScore().doubleValue());
                        }
                    });
                    trend.setValues(values);
                    return trend;
                })
                .sorted(Comparator.comparing(EffectStatisticsDTO.TrendData::getDate))
                .collect(Collectors.toList());

        dto.setTrends(trends);

        return dto;
    }

    /**
     * 获取转化率统计
     */
    public Map<String, Object> getConversionStatistics(Long brandId, String battlefieldType) {
        LambdaQueryWrapper<EffectData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EffectData::getBrandId, brandId)
                .eq(EffectData::getDataDate, LocalDate.now())
                .isNotNull(EffectData::getConversionRate);

        if (StringUtils.hasText(battlefieldType)) {
            wrapper.eq(EffectData::getBattlefield, battlefieldType);
        }

        List<EffectData> dataList = effectDataMapper.selectList(wrapper);

        Map<String, Object> stats = new HashMap<>();
        if (!dataList.isEmpty()) {
            double avgConversion = dataList.stream()
                    .filter(d -> d.getConversionRate() != null)
                    .mapToDouble(d -> d.getConversionRate().doubleValue())
                    .average()
                    .orElse(0.0);
            stats.put("averageConversion", avgConversion);
            stats.put("maxConversion", dataList.stream()
                    .filter(d -> d.getConversionRate() != null)
                    .mapToDouble(d -> d.getConversionRate().doubleValue())
                    .max().orElse(0.0));
            stats.put("minConversion", dataList.stream()
                    .filter(d -> d.getConversionRate() != null)
                    .mapToDouble(d -> d.getConversionRate().doubleValue())
                    .min().orElse(0.0));
        }

        return stats;
    }
}
