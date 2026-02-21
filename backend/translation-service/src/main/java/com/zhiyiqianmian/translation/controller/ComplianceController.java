package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.ComplianceCheckRequest;
import com.zhiyiqianmian.translation.dto.ComplianceCheckResponse;
import com.zhiyiqianmian.translation.entity.ComplianceCheckRecord;
import com.zhiyiqianmian.translation.entity.ComplianceRule;
import com.zhiyiqianmian.translation.mapper.ComplianceCheckRecordMapper;
import com.zhiyiqianmian.translation.mapper.ComplianceRuleMapper;
import com.zhiyiqianmian.translation.service.ComplianceChecker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 合规校验控制器 - 核心服务层
 */
@Slf4j
@RestController
@RequestMapping("/compliance")
public class ComplianceController {

    @Autowired
    private ComplianceChecker complianceChecker;

    @Autowired
    private ComplianceRuleMapper complianceRuleMapper;

    @Autowired
    private ComplianceCheckRecordMapper checkRecordMapper;

    /**
     * 合规校验
     */
    @PostMapping("/check")
    public Result<ComplianceCheckResponse> checkCompliance(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestBody ComplianceCheckRequest request) {
        log.info("合规校验请求: market={}, category={}", request.getMarket(), request.getCategory());
        ComplianceCheckResponse response = complianceChecker.checkCompliance(request);
        return Result.success(response);
    }

    /**
     * 批量合规校验
     */
    @PostMapping("/batch-check")
    public Result<List<ComplianceCheckResponse>> batchCheckCompliance(
            @RequestHeader(value = "X-User-Id", required = false) String userIdStr,
            @RequestBody List<ComplianceCheckRequest> requests) {
        log.info("批量合规校验请求，数量: {}", requests.size());
        List<ComplianceCheckResponse> responses = complianceChecker.batchCheck(requests);
        return Result.success(responses);
    }

    /**
     * 获取合规规则列表
     */
    @GetMapping("/rules")
    public Result<List<ComplianceRule>> getRules(
            @RequestParam(required = false) String market,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String ruleType) {
        // 简化实现，实际应该使用Service层
        return Result.success(complianceRuleMapper.selectList(null));
    }

    /**
     * 获取校验历史记录
     */
    @GetMapping("/check-history")
    public Result<List<ComplianceCheckRecord>> getCheckHistory(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestParam(required = false) Long brandId) {
        // 简化实现
        return Result.success(checkRecordMapper.selectList(null));
    }
}
