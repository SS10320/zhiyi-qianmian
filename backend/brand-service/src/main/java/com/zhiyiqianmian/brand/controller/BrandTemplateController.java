package com.zhiyiqianmian.brand.controller;

import com.zhiyiqianmian.brand.entity.BrandStyleTemplate;
import com.zhiyiqianmian.brand.mapper.BrandStyleTemplateMapper;
import com.zhiyiqianmian.common.result.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品牌风格模板控制器 - 核心服务层
 */
@Slf4j
@RestController
@RequestMapping("/api/brand/template")
public class BrandTemplateController {

    @Autowired
    private BrandStyleTemplateMapper templateMapper;

    /**
     * 获取所有模板
     */
    @GetMapping("/list")
    public Result<List<BrandStyleTemplate>> getTemplates(
            @RequestParam(required = false) String styleType,
            @RequestParam(required = false) String industry) {
        LambdaQueryWrapper<BrandStyleTemplate> wrapper = new LambdaQueryWrapper<>();
        if (styleType != null) {
            wrapper.eq(BrandStyleTemplate::getStyleType, styleType);
        }
        if (industry != null) {
            wrapper.eq(BrandStyleTemplate::getIndustry, industry);
        }
        wrapper.orderByDesc(BrandStyleTemplate::getUsageCount);
        List<BrandStyleTemplate> templates = templateMapper.selectList(wrapper);
        return Result.success(templates);
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/{id}")
    public Result<BrandStyleTemplate> getTemplate(@PathVariable Long id) {
        BrandStyleTemplate template = templateMapper.selectById(id);
        return Result.success(template);
    }
}
