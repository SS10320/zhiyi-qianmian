package com.zhiyiqianmian.data.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.data.dto.MarketTrendResponse;
import com.zhiyiqianmian.data.entity.CulturalHotspot;
import com.zhiyiqianmian.data.entity.MarketData;
import com.zhiyiqianmian.data.mapper.CulturalHotspotMapper;
import com.zhiyiqianmian.data.mapper.MarketDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 市场数据服务 - 核心服务层
 */
@Slf4j
@Service
public class MarketDataService {

    @Autowired
    private MarketDataMapper marketDataMapper;

    @Autowired
    private CulturalHotspotMapper culturalHotspotMapper;

    /**
     * 获取市场趋势数据
     */
    public MarketTrendResponse getMarketTrends(String market, String category, Integer days) {
        if (days == null || days <= 0) {
            days = 30; // 默认30天
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        // 查询市场数据
        LambdaQueryWrapper<MarketData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketData::getMarket, market)
                .ge(MarketData::getDataDate, startDate)
                .le(MarketData::getDataDate, endDate)
                .orderByAsc(MarketData::getDataDate);

        if (StringUtils.hasText(category)) {
            wrapper.eq(MarketData::getCategory, category);
        }

        List<MarketData> marketDataList = marketDataMapper.selectList(wrapper);

        // 构建趋势点
        List<MarketTrendResponse.TrendPoint> trends = marketDataList.stream()
                .collect(Collectors.groupingBy(MarketData::getDataDate))
                .entrySet().stream()
                .map(entry -> {
                    MarketTrendResponse.TrendPoint point = new MarketTrendResponse.TrendPoint();
                    point.setDate(entry.getKey().toString());
                    point.setSearchVolume(entry.getValue().stream()
                            .mapToInt(MarketData::getSearchVolume)
                            .sum());
                    // 计算趋势
                    String avgTrend = entry.getValue().stream()
                            .map(MarketData::getTrend)
                            .filter(t -> t != null)
                            .findFirst()
                            .orElse("平稳");
                    point.setTrend(avgTrend);
                    return point;
                })
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .collect(Collectors.toList());

        // 获取热门关键词
        List<String> hotKeywords = marketDataList.stream()
                .filter(m -> m.getSearchVolume() != null && m.getSearchVolume() > 0)
                .sorted((a, b) -> b.getSearchVolume().compareTo(a.getSearchVolume()))
                .limit(10)
                .map(MarketData::getKeyword)
                .filter(k -> k != null)
                .distinct()
                .collect(Collectors.toList());

        // 获取文化热点
        List<CulturalHotspot> hotspots = culturalHotspotMapper.selectList(
                new LambdaQueryWrapper<CulturalHotspot>()
                        .eq(CulturalHotspot::getMarket, market)
                        .eq(CulturalHotspot::getIsActive, 1)
                        .le(CulturalHotspot::getStartDate, LocalDate.now())
                        .ge(CulturalHotspot::getEndDate, LocalDate.now())
        );

        List<MarketTrendResponse.CulturalHotspotDTO> hotspotDTOs = hotspots.stream()
                .map(h -> {
                    MarketTrendResponse.CulturalHotspotDTO dto = new MarketTrendResponse.CulturalHotspotDTO();
                    dto.setTitle(h.getHotspotTitle());
                    dto.setContent(h.getHotspotContent());
                    dto.setType(h.getHotspotType());
                    dto.setImpactLevel(h.getImpactLevel());
                    if (StringUtils.hasText(h.getRelatedKeywords())) {
                        dto.setRelatedKeywords(List.of(h.getRelatedKeywords().split(",")));
                    }
                    return dto;
                })
                .collect(Collectors.toList());

        // 构建响应
        MarketTrendResponse response = new MarketTrendResponse();
        response.setTrends(trends);
        response.setHotKeywords(hotKeywords);
        response.setCulturalHotspots(hotspotDTOs);

        // 计算汇总
        MarketTrendResponse.MarketSummary summary = new MarketTrendResponse.MarketSummary();
        summary.setTotalSearchVolume(trends.stream()
                .mapToInt(MarketTrendResponse.TrendPoint::getSearchVolume)
                .sum());
        summary.setTopKeyword(hotKeywords.isEmpty() ? null : hotKeywords.get(0));
        response.setSummary(summary);

        return response;
    }

    /**
     * 获取热门关键词
     */
    public List<String> getHotKeywords(String market, String category, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        LambdaQueryWrapper<MarketData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketData::getMarket, market)
                .eq(MarketData::getDataDate, LocalDate.now())
                .orderByDesc(MarketData::getSearchVolume)
                .last("LIMIT " + limit);

        if (StringUtils.hasText(category)) {
            wrapper.eq(MarketData::getCategory, category);
        }

        return marketDataMapper.selectList(wrapper).stream()
                .map(MarketData::getKeyword)
                .filter(k -> k != null)
                .collect(Collectors.toList());
    }
}
