package com.zhiyiqianmian.brand.controller;

import com.zhiyiqianmian.brand.dto.*;
import com.zhiyiqianmian.brand.entity.BrandVersion;
import com.zhiyiqianmian.brand.service.BrandProfileGenerator;
import com.zhiyiqianmian.brand.service.BrandService;
import com.zhiyiqianmian.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品牌控制器 - 核心服务层
 */
@Slf4j
@RestController
@RequestMapping("/api/brand")
public class BrandController {

    @Autowired
    private BrandService brandService;

    @Autowired
    private BrandProfileGenerator profileGenerator;

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    public Result<String> health() {
        log.debug("健康检查请求");
        return Result.success("brand-service is running");
    }

    /**
     * 创建品牌
     */
    @PostMapping
    public Result<BrandResponse> createBrand(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody BrandCreateRequest request) {
        Long userId = Long.parseLong(userIdStr);
        log.info("创建品牌: userId={}, name={}", userId, request.getName());
        BrandResponse response = brandService.createBrand(userId, request);
        return Result.success(response);
    }

    /**
     * 更新品牌
     */
    @PutMapping("/{id}")
    public Result<BrandResponse> updateBrand(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @RequestBody BrandUpdateRequest request) {
        Long userId = Long.parseLong(userIdStr);
        log.info("更新品牌: userId={}, brandId={}", userId, id);
        BrandResponse response = brandService.updateBrand(userId, id, request);
        return Result.success(response);
    }

    /**
     * 获取品牌详情
     */
    @GetMapping("/{id}")
    public Result<BrandResponse> getBrand(@PathVariable Long id) {
        BrandResponse response = brandService.getBrand(id);
        return Result.success(response);
    }

    /**
     * 获取用户的品牌列表
     */
    @GetMapping("/list")
    public Result<List<BrandResponse>> getUserBrands(
            @RequestHeader("X-User-Id") String userIdStr) {
        Long userId = Long.parseLong(userIdStr);
        List<BrandResponse> brands = brandService.getUserBrands(userId);
        return Result.success(brands);
    }

    /**
     * 删除品牌
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteBrand(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id) {
        Long userId = Long.parseLong(userIdStr);
        brandService.deleteBrand(userId, id);
        return Result.success();
    }

    /**
     * 获取品牌版本历史
     */
    @GetMapping("/{id}/versions")
    public Result<List<BrandVersion>> getBrandVersions(@PathVariable Long id) {
        List<BrandVersion> versions = brandService.getBrandVersions(id);
        return Result.success(versions);
    }

    /**
     * 回滚到指定版本
     */
    @PostMapping("/{id}/rollback/{version}")
    public Result<BrandResponse> rollbackToVersion(
            @RequestHeader("X-User-Id") String userIdStr,
            @PathVariable Long id,
            @PathVariable String version) {
        Long userId = Long.parseLong(userIdStr);
        BrandResponse response = brandService.rollbackToVersion(userId, id, version);
        return Result.success(response);
    }

    /**
     * 智能生成品牌档案（预览）
     * 根据输入信息生成品牌档案预览，不保存到数据库
     */
    @PostMapping("/generate-preview")
    public Result<BrandProfileDTO> generatePreview(@RequestBody BrandCreateRequest request) {
        log.info("生成品牌档案预览: name={}, styleType={}, industry={}", 
                request.getName(), request.getStyleType(), request.getIndustry());
        // 调用生成器生成预览，不保存到数据库
        BrandProfileDTO preview = profileGenerator.generateProfile(request);
        return Result.success(preview);
    }
}
