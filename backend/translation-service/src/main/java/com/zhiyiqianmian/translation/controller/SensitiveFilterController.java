package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.SensitiveFilterRequest;
import com.zhiyiqianmian.translation.dto.SensitiveFilterResponse;
import com.zhiyiqianmian.translation.service.SensitiveInfoFilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 敏感信息过滤 API - 接入层
 */
@RestController
@RequestMapping("/sensitive")
@RequiredArgsConstructor
public class SensitiveFilterController {

    private final SensitiveInfoFilterService sensitiveInfoFilterService;

    @PostMapping("/filter")
    public Result<SensitiveFilterResponse> filter(@RequestBody SensitiveFilterRequest req) {
        return Result.success(sensitiveInfoFilterService.filter(req));
    }
}

