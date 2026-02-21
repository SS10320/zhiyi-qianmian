package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.auth.dto.*;
import com.zhiyiqianmian.auth.service.SubscriptionService;
import com.zhiyiqianmian.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SaaS 订阅/权限/配额 API - 接入层（4.1）
 */
@RestController
@RequestMapping("/saas")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/plans")
    public Result<List<PlanDetailResponse>> listPlans() {
        return Result.success(subscriptionService.listPlans());
    }

    @GetMapping("/subscription/{userId}")
    public Result<SubscriptionResponse> getCurrent(@PathVariable Long userId) {
        return Result.success(subscriptionService.getCurrentSubscription(userId));
    }

    @PostMapping("/subscribe")
    public Result<SubscriptionResponse> subscribe(@RequestBody SubscribeRequest req) {
        return Result.success(subscriptionService.subscribe(req));
    }

    /**
     * 权限/配额校验（不扣减）
     */
    @PostMapping("/entitlement/check")
    public Result<EntitlementCheckResponse> check(@RequestBody EntitlementCheckRequest req) {
        return Result.success(subscriptionService.checkEntitlement(req));
    }

    /**
     * 配额扣减（成功执行后由业务侧调用）
     */
    @PostMapping("/quota/consume")
    public Result<EntitlementCheckResponse> consume(@RequestBody EntitlementCheckRequest req) {
        return Result.success(subscriptionService.consumeQuota(req));
    }
}

