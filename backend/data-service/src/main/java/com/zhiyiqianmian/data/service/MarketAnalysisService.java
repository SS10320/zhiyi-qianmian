package com.zhiyiqianmian.data.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.dto.MarketTrendDTO;
import com.zhiyiqianmian.data.entity.MarketData;
import com.zhiyiqianmian.data.mapper.MarketDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 市场分析服务 - 核心服务层
 */
@Slf4j
@Service
public class MarketAnalysisService {

    @Autowired
    private MarketDataMapper marketDataMapper;

    /**
     * 获取市场趋势
     */
    public MarketTrendDTO getMarketTrends(String targetMarket, String category, Integer days) {
        if (days == null || days <= 0) {
            days = 30; // 默认30天
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        LambdaQueryWrapper<MarketData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketData::getMarket, targetMarket)
                .ge(MarketData::getDataDate, startDate)
                .le(MarketData::getDataDate, endDate)
                .orderByAsc(MarketData::getDataDate);

        if (StringUtils.hasText(category)) {
            wrapper.eq(MarketData::getCategory, category);
        }

        List<MarketData> dataList = marketDataMapper.selectList(wrapper);

        MarketTrendDTO dto = new MarketTrendDTO();
        dto.setTargetMarket(targetMarket);
        dto.setCategory(category);

        // 构建趋势点
        List<MarketTrendDTO.TrendPoint> trends = dataList.stream()
                .map(data -> {
                    MarketTrendDTO.TrendPoint point = new MarketTrendDTO.TrendPoint();
                    point.setDate(data.getDataDate() != null ? data.getDataDate().format(DateTimeFormatter.ISO_DATE) : "");
                    // 使用 searchVolume 作为数值
                    point.setValue(data.getSearchVolume() != null ? data.getSearchVolume().doubleValue() : 0.0);
                    // 使用 trend 字段作为方向
                    point.setDirection(data.getTrend() != null ? data.getTrend() : "stable");
                    return point;
                })
                .collect(Collectors.toList());

        dto.setTrends(trends);

        // 计算统计信息
        Map<String, Object> statistics = new HashMap<>();
        if (!trends.isEmpty()) {
            double avgValue = trends.stream()
                    .mapToDouble(MarketTrendDTO.TrendPoint::getValue)
                    .average()
                    .orElse(0.0);
            statistics.put("averageValue", avgValue);
            statistics.put("maxValue", trends.stream().mapToDouble(MarketTrendDTO.TrendPoint::getValue).max().orElse(0.0));
            statistics.put("minValue", trends.stream().mapToDouble(MarketTrendDTO.TrendPoint::getValue).min().orElse(0.0));
        }
        dto.setStatistics(statistics);

        return dto;
    }

    /**
     * 获取热门关键词
     */
    public List<Map<String, Object>> getHotKeywords(String targetMarket, String category, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        LambdaQueryWrapper<MarketData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketData::getMarket, targetMarket)
                .eq(MarketData::getDataDate, LocalDate.now())
                .isNotNull(MarketData::getKeyword)
                .orderByDesc(MarketData::getSearchVolume)
                .last("LIMIT " + limit);

        if (StringUtils.hasText(category)) {
            wrapper.eq(MarketData::getCategory, category);
        }

        List<MarketData> dataList = marketDataMapper.selectList(wrapper);

        return dataList.stream()
                .map(data -> {
                    Map<String, Object> keyword = new HashMap<>();
                    keyword.put("keyword", data.getKeyword());
                    keyword.put("searchVolume", data.getSearchVolume());
                    keyword.put("trend", data.getTrend());
                    keyword.put("trendPercentage", data.getTrendPercentage());
                    keyword.put("competitionLevel", data.getCompetitionLevel());
                    return keyword;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取文化热点
     */
    public List<Map<String, Object>> getCulturalHotspots(String targetMarket, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }

        LambdaQueryWrapper<MarketData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketData::getMarket, targetMarket)
                .eq(MarketData::getDataDate, LocalDate.now())
                .orderByDesc(MarketData::getSearchVolume)
                .last("LIMIT " + limit);

        List<MarketData> dataList = marketDataMapper.selectList(wrapper);

        return dataList.stream()
                .map(data -> {
                    Map<String, Object> hotspot = new HashMap<>();
                    hotspot.put("title", data.getKeyword());
                    hotspot.put("searchVolume", data.getSearchVolume());
                    hotspot.put("trend", data.getTrend());
                    hotspot.put("trendPercentage", data.getTrendPercentage());
                    hotspot.put("competitionLevel", data.getCompetitionLevel());
                    hotspot.put("category", data.getCategory());
                    return hotspot;
                })
                .collect(Collectors.toList());
    }
}
