package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.service.TrendAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 趋势分析控制器
 *
 * 主要用于手动触发一次趋势分析任务，方便调试和前端集成调用。
 * 实际生产环境可以只依赖定时任务，或在此基础上扩展更多查询接口。
 */
@Slf4j
@RestController
@RequestMapping("/api/translation/trend-analysis")
public class TrendAnalysisController {

    private final TrendAnalysisService trendAnalysisService;

    public TrendAnalysisController(TrendAnalysisService trendAnalysisService) {
        this.trendAnalysisService = trendAnalysisService;
    }

    /**
     * 手动触发一次“最近30天全量商品”的趋势分析任务
     */
    @PostMapping("/run-once")
    public ResponseEntity<Result<String>> runOnce() {
        try {
            log.info("收到手动触发趋势分析任务的请求");
            trendAnalysisService.runDailyTrendAnalysis();
            return ResponseEntity.ok(Result.success("趋势分析任务已启动，请稍后在 Metabase 中查看 data_analysis_result 表"));
        } catch (Exception e) {
            log.error("手动触发趋势分析任务失败", e);
            return ResponseEntity.status(500)
                    .body(Result.error(500, "趋势分析任务执行失败: " + e.getMessage()));
        }
    }

    /**
     * 测试单个商品的分析（用于调试）
     * 
     * @param productId 商品ID，例如 A001 或 B002
     * @return 分析结果
     */
    @PostMapping("/test-single")
    public ResponseEntity<Result<String>> testSingleProduct(@RequestParam("productId") String productId) {
        try {
            log.info("收到单个商品测试分析请求: productId={}", productId);
            
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(30);
            
            trendAnalysisService.analyzeSingleProductTrend(productId, startDate, endDate);
            
            return ResponseEntity.ok(Result.success(
                String.format("商品 %s 的分析已完成，请检查 data_analysis_result 表", productId)
            ));
        } catch (Exception e) {
            log.error("单个商品分析失败: productId={}", productId, e);
            return ResponseEntity.status(500)
                    .body(Result.error(500, 
                        String.format("商品 %s 分析失败: %s", productId, e.getMessage())));
        }
    }
}

