package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.dto.TranslationResponse;
import com.zhiyiqianmian.translation.service.TranslationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 转译控制器 - 核心服务层
 * 处理转译相关的HTTP请求
 */
@Slf4j
@RestController
@RequestMapping("/translation")
public class TranslationController {

    @Autowired
    private TranslationService translationService;

    /**
     * 单文本转译
     */
    @PostMapping("/translate")
    public Result<TranslationResponse> translate(@RequestBody TranslationRequest request) {
        log.info("收到转译请求: {}", request);
        TranslationResponse response = translationService.translate(request);
        return Result.success(response);
    }

    /**
     * 批量转译
     */
    @PostMapping("/batch")
    public Result<?> batchTranslate(@RequestBody java.util.List<TranslationRequest> requests) {
        log.info("收到批量转译请求，数量: {}", requests.size());
        List<TranslationResponse> responses = translationService.batchTranslate(requests);
        return Result.success(responses);
    }

    /**
     * 识别战场类型
     */
    @PostMapping("/detect-battlefield")
    public Result<String> detectBattlefield(@RequestBody TranslationRequest request) {
        log.info("识别战场类型: category={}", request.getCategory());
        String battlefield = translationService.detectBattlefield(request.getCategory());
        return Result.success(battlefield);
    }

    /**
     * 获取转译历史
     */
    @GetMapping("/history")
    public Result<?> getHistory(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long brandId) {
        return Result.success(translationService.getHistory(page, size, brandId));
    }

    /**
     * 获取转译详情
     */
    @GetMapping("/{id}")
    public Result<?> getDetail(@PathVariable Long id) {
        return Result.success(translationService.getDetail(id));
    }
}
