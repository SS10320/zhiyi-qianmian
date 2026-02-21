package com.zhiyiqianmian.translation.scheduler;

import com.zhiyiqianmian.translation.service.TrendAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 趋势分析定时任务
 *
 * 默认每天凌晨 2:30 运行一次，对最近 30 天的商品销售数据进行趋势分析，
 * 并将结果写入 data_analysis_result 表。
 */
@Slf4j
@Component
public class TrendAnalysisScheduler {

    private final TrendAnalysisService trendAnalysisService;

    public TrendAnalysisScheduler(TrendAnalysisService trendAnalysisService) {
        this.trendAnalysisService = trendAnalysisService;
    }

    /**
     * 每天凌晨 2:30 执行一次
     *
     * cron 表达式格式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 30 2 * * ?")
    public void runDailyTrendJob() {
        try {
            log.info("【定时任务】开始执行每日趋势分析任务");
            trendAnalysisService.runDailyTrendAnalysis();
            log.info("【定时任务】每日趋势分析任务执行完成");
        } catch (Exception e) {
            log.error("【定时任务】每日趋势分析任务执行失败", e);
        }
    }
}

