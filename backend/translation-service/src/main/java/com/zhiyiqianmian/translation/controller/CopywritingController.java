package com.zhiyiqianmian.translation.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.translation.dto.*;
import com.zhiyiqianmian.translation.service.CopywritingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文案资产/版本/平台变体 API - 接入层
 */
@RestController
@RequestMapping("/copywriting")
@RequiredArgsConstructor
public class CopywritingController {

    private final CopywritingService copywritingService;

    @PostMapping("/assets")
    public Result<CopywritingAssetResponse> createAsset(@RequestBody CopywritingAssetCreateRequest req) {
        return Result.success(copywritingService.createAsset(req));
    }

    @GetMapping("/assets/{id}")
    public Result<CopywritingAssetResponse> getAsset(@PathVariable Long id) {
        return Result.success(copywritingService.getAsset(id));
    }

    @PostMapping("/versions")
    public Result<CopywritingVersionResponse> createVersion(@RequestBody CopywritingVersionCreateRequest req) {
        return Result.success(copywritingService.createVersion(req));
    }

    @GetMapping("/assets/{assetId}/versions")
    public Result<List<CopywritingVersionResponse>> listVersions(@PathVariable Long assetId) {
        return Result.success(copywritingService.listVersions(assetId));
    }

    @PostMapping("/variants")
    public Result<CopywritingVariantResponse> createVariant(@RequestBody CopywritingVariantCreateRequest req) {
        return Result.success(copywritingService.createVariant(req));
    }

    @GetMapping("/assets/{assetId}/variants")
    public Result<List<CopywritingVariantResponse>> listVariants(
            @PathVariable Long assetId,
            @RequestParam(required = false) String baseVersion
    ) {
        return Result.success(copywritingService.listVariants(assetId, baseVersion));
    }
}

