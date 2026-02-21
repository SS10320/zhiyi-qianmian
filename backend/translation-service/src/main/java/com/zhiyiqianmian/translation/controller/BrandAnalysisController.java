package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.BrandAnalysisRequest;
import com.zhiyiqianmian.translation.dto.BrandAnalysisResponse;
import com.zhiyiqianmian.translation.service.BrandAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 品牌分析控制器
 * 用于品牌登记后的AI分析和战场判断
 */
@Slf4j
@RestController
@RequestMapping("/api/translation/brand")
public class BrandAnalysisController {

    @Autowired
    private BrandAnalysisService brandAnalysisService;

    /**
     * 分析品牌信息并判断战场类型
     * @param request 品牌分析请求
     * @param userIdStr 用户ID（从请求头获取，格式：X-User-Id）
     */
    @PostMapping("/analyze")
    public ResponseEntity<Result<BrandAnalysisResponse>> analyzeBrand(
            @RequestBody BrandAnalysisRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr) {
        
        Long userId = null;
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                log.warn("X-User-Id格式错误: {}", userIdStr);
            }
        }
        
        log.info("收到品牌分析请求: userId={}, storeName={}, skuName={}", userId, request.getStoreName(), request.getSkuName());
        
        if (userId == null) {
            log.warn("请求头中未找到X-User-Id，品牌登记信息将无法关联用户");
            return ResponseEntity.status(400)
                    .body(Result.error(400, "缺少用户ID，请在请求头中提供X-User-Id"));
        }
        
        try {
            BrandAnalysisResponse response = brandAnalysisService.analyzeBrand(request, userId);
            return ResponseEntity.ok(Result.success(response));
        } catch (Exception e) {
            log.error("品牌分析失败", e);
            return ResponseEntity.status(500)
                    .body(Result.error(500, "品牌分析失败: " + e.getMessage()));
        }
    }
}
