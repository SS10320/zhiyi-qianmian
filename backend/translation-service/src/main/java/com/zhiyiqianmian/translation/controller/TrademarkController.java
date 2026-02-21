package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.TrademarkSearchRequest;
import com.zhiyiqianmian.translation.dto.TrademarkSearchResponse;
import com.zhiyiqianmian.translation.service.TrademarkSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商标冲突检索 API - 接入层
 */
@RestController
@RequestMapping("/trademark")
@RequiredArgsConstructor
public class TrademarkController {

    private final TrademarkSearchService trademarkSearchService;

    @PostMapping("/search")
    public Result<TrademarkSearchResponse> search(@RequestBody TrademarkSearchRequest req) {
        return Result.success(trademarkSearchService.search(req));
    }
}

