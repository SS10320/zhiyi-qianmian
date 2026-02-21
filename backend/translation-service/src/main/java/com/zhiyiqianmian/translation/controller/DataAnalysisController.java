package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.DataAnalysisRequest;
import com.zhiyiqianmian.translation.dto.DataAnalysisResponse;
import com.zhiyiqianmian.translation.service.DataAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 数据分析控制器
 * 提供数据查询、分析和可视化功能（基于数据库和 BI 工具）
 */
@Slf4j
@RestController
@RequestMapping("/api/translation/data-analysis")
public class DataAnalysisController {

    @Autowired
    private DataAnalysisService dataAnalysisService;

    /**
     * 执行数据分析查询
     * 
     * @param request 查询请求
     * @param userIdStr 用户ID（从请求头获取）
     * @return 数据分析响应
     */
    @PostMapping("/analyze")
    public ResponseEntity<Result<DataAnalysisResponse>> analyzeData(
            @RequestBody DataAnalysisRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Long userId = null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                log.warn("X-User-Id格式错误: {}", userIdStr);
            }
        }
        
        log.info("收到数据分析请求: userId={}, queryType={}, analysisDimension={}", 
                userId, request.getQueryType(), request.getAnalysisDimension());
        
        if (userId == null) {
            log.warn("请求头中未找到X-User-Id");
            return ResponseEntity.status(400)
                    .body(Result.error(400, "缺少用户ID，请在请求头中提供X-User-Id"));
        }
        
        try {
            DataAnalysisResponse response = dataAnalysisService.analyzeData(request, userId);
            return ResponseEntity.ok(Result.success(response));
        } catch (Exception e) {
            log.error("数据分析失败", e);
            return ResponseEntity.status(500)
                    .body(Result.error(500, "数据分析失败: " + e.getMessage()));
        }
    }

    /**
     * 快速查询（简化接口）
     * 支持自然语言查询
     * 
     * @param query 查询内容（关键词或自然语言问题）
     * @param timeRange 时间范围
     * @param userIdStr 用户ID
     * @return 数据分析响应
     */
    @GetMapping("/quick-query")
    public ResponseEntity<Result<DataAnalysisResponse>> quickQuery(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "30d") String timeRange,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Long userId = null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                log.warn("X-User-Id格式错误: {}", userIdStr);
            }
        }
        
        log.info("收到快速查询请求: userId={}, query={}", userId, query);
        
        if (userId == null) {
            return ResponseEntity.status(400)
                    .body(Result.error(400, "缺少用户ID"));
        }
        
        try {
            // 判断是自然语言查询还是关键词搜索
            DataAnalysisRequest request = new DataAnalysisRequest();
            if (query.contains("?") || query.contains("？") || query.contains("为什么") || 
                query.contains("如何") || query.contains("什么") || query.contains("怎么") ||
                query.contains("趋势") || query.contains("分析")) {
                // 自然语言查询
                request.setQueryType("trend");
                request.setNaturalLanguageQuery(query);
            } else {
                // 关键词搜索
                request.setQueryType("trend");
                request.setKeyword(query);
            }
            request.setTimeRange(timeRange);
            
            DataAnalysisResponse response = dataAnalysisService.analyzeData(request, userId);
            return ResponseEntity.ok(Result.success(response));
        } catch (Exception e) {
            log.error("快速查询失败", e);
            return ResponseEntity.status(500)
                    .body(Result.error(500, "查询失败: " + e.getMessage()));
        }
    }
}
