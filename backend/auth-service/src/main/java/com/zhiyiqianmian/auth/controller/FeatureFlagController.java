package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.auth.dto.FeatureFlagCheckRequest;
import com.zhiyiqianmian.auth.dto.UserFeedbackCreateRequest;
import com.zhiyiqianmian.auth.service.FeatureFlagService;
import com.zhiyiqianmian.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 第五板块：迭代反馈机制（功能灰度 + 用户反馈）
 */
@RestController
@RequestMapping("/iter")
@RequiredArgsConstructor
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;

    @PostMapping("/feature/check")
    public Result<Boolean> checkFeature(@RequestBody FeatureFlagCheckRequest req) {
        return Result.success(featureFlagService.isEnabledForUser(req));
    }

    @PostMapping("/feedback")
    public Result<?> feedback(@RequestBody UserFeedbackCreateRequest req) {
        featureFlagService.submitFeedback(req);
        return Result.success("ok");
    }
}

