package com.zhiyiqianmian.brand.service;

import com.zhiyiqianmian.brand.dto.BrandCreateRequest;
import com.zhiyiqianmian.brand.dto.BrandProfileDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 品牌档案智能生成器 - 核心服务层
 * 根据输入信息智能生成品牌档案
 */
@Slf4j
@Service
public class BrandProfileGenerator {

    /**
     * 智能生成品牌档案
     */
    public BrandProfileDTO generateProfile(BrandCreateRequest request) {
        log.info("开始智能生成品牌档案: name={}, styleType={}, industry={}", 
                request.getName(), request.getStyleType(), request.getIndustry());

        BrandProfileDTO profile = new BrandProfileDTO();

        // 生成品牌基本信息
        profile.setBrandInfo(generateBrandInfo(request));

        // 生成风格画像
        profile.setStyleProfile(generateStyleProfile(request));

        // 生成转译规则
        profile.setTranslationRules(generateTranslationRules(request));

        // 生成元数据
        profile.setMetadata(generateMetadata());

        log.info("品牌档案生成完成");
        return profile;
    }

    /**
     * 生成品牌基本信息
     */
    private BrandProfileDTO.BrandInfo generateBrandInfo(BrandCreateRequest request) {
        BrandProfileDTO.BrandInfo brandInfo = new BrandProfileDTO.BrandInfo();
        brandInfo.setName(request.getName());
        brandInfo.setIndustry(request.getIndustry() != null ? request.getIndustry() : "其他");

        // 根据行业推荐目标市场
        List<String> targetMarkets = recommendTargetMarkets(request.getIndustry());
        brandInfo.setTargetMarket(targetMarkets);

        return brandInfo;
    }

    /**
     * 生成风格画像
     */
    private BrandProfileDTO.StyleProfile generateStyleProfile(BrandCreateRequest request) {
        BrandProfileDTO.StyleProfile styleProfile = new BrandProfileDTO.StyleProfile();

        // 确定风格类型
        String styleType = request.getStyleType();
        if (!StringUtils.hasText(styleType)) {
            styleType = recommendStyleType(request.getIndustry());
        }
        styleProfile.setStyleType(styleType);

        // 生成语调特征
        styleProfile.setTone(generateTone(styleType));

        // 生成品牌个性
        styleProfile.setPersonality(generatePersonality(styleType));

        // 生成关键词
        styleProfile.setKeywords(generateKeywords(styleType, request.getIndustry()));

        return styleProfile;
    }

    /**
     * 生成转译规则
     */
    private BrandProfileDTO.TranslationRules generateTranslationRules(BrandCreateRequest request) {
        BrandProfileDTO.TranslationRules rules = new BrandProfileDTO.TranslationRules();

        String styleType = request.getStyleType();
        if (!StringUtils.hasText(styleType)) {
            styleType = recommendStyleType(request.getIndustry());
        }

        // 根据风格类型设置规则
        switch (styleType) {
            case "专业信任型":
                rules.setSentenceLength("中等");
                rules.setPunctuationStyle("标准");
                break;
            case "高感知身份型":
                rules.setSentenceLength("长句");
                rules.setPunctuationStyle("丰富");
                break;
            case "情感共鸣型":
                rules.setSentenceLength("中等");
                rules.setPunctuationStyle("标准");
                break;
            case "性价比导向型":
                rules.setSentenceLength("短句");
                rules.setPunctuationStyle("简洁");
                break;
            case "创新科技型":
                rules.setSentenceLength("中等");
                rules.setPunctuationStyle("标准");
                break;
            default:
                rules.setSentenceLength("中等");
                rules.setPunctuationStyle("标准");
        }

        // 文化适配规则
        BrandProfileDTO.CulturalAdaptation culturalAdaptation = new BrandProfileDTO.CulturalAdaptation();
        culturalAdaptation.setUseLocalExamples(true);
        culturalAdaptation.setAdaptUnits(true);
        culturalAdaptation.setAdaptDateFormats(true);
        rules.setCulturalAdaptation(culturalAdaptation);

        return rules;
    }

    /**
     * 生成元数据
     */
    private BrandProfileDTO.Metadata generateMetadata() {
        BrandProfileDTO.Metadata metadata = new BrandProfileDTO.Metadata();
        metadata.setVersion("1.0.0");
        metadata.setCreatedAt(LocalDateTime.now().toString());
        return metadata;
    }

    /**
     * 生成语调特征
     */
    private BrandProfileDTO.Tone generateTone(String styleType) {
        BrandProfileDTO.Tone tone = new BrandProfileDTO.Tone();

        switch (styleType) {
            case "专业信任型":
                tone.setFormality("正式");
                tone.setWarmth("中性");
                tone.setEnergy("中等活力");
                break;
            case "高感知身份型":
                tone.setFormality("正式");
                tone.setWarmth("中性");
                tone.setEnergy("低活力");
                break;
            case "情感共鸣型":
                tone.setFormality("半正式");
                tone.setWarmth("温暖");
                tone.setEnergy("高活力");
                break;
            case "性价比导向型":
                tone.setFormality("半正式");
                tone.setWarmth("中性");
                tone.setEnergy("中等活力");
                break;
            case "创新科技型":
                tone.setFormality("半正式");
                tone.setWarmth("中性");
                tone.setEnergy("高活力");
                break;
            default:
                tone.setFormality("半正式");
                tone.setWarmth("中性");
                tone.setEnergy("中等活力");
        }

        return tone;
    }

    /**
     * 生成品牌个性
     */
    private List<String> generatePersonality(String styleType) {
        Map<String, List<String>> personalityMap = new HashMap<>();
        personalityMap.put("专业信任型", Arrays.asList("专业", "可靠", "权威"));
        personalityMap.put("高感知身份型", Arrays.asList("精致", "高端", "优雅"));
        personalityMap.put("情感共鸣型", Arrays.asList("温暖", "亲切", "人性化"));
        personalityMap.put("性价比导向型", Arrays.asList("实用", "可靠", "实惠"));
        personalityMap.put("创新科技型", Arrays.asList("创新", "科技", "前沿"));

        return personalityMap.getOrDefault(styleType, Arrays.asList("专业", "可靠"));
    }

    /**
     * 生成关键词
     */
    private List<String> generateKeywords(String styleType, String industry) {
        List<String> keywords = new ArrayList<>();

        // 根据风格类型添加关键词
        Map<String, List<String>> styleKeywords = new HashMap<>();
        styleKeywords.put("专业信任型", Arrays.asList("专业", "可靠", "权威", "认证", "标准"));
        styleKeywords.put("高感知身份型", Arrays.asList("尊贵", "独特", "精致", "品味", "身份"));
        styleKeywords.put("情感共鸣型", Arrays.asList("情感", "故事", "温暖", "共鸣", "人性"));
        styleKeywords.put("性价比导向型", Arrays.asList("实惠", "性价比", "实用", "优惠", "价值"));
        styleKeywords.put("创新科技型", Arrays.asList("创新", "科技", "智能", "前沿", "未来"));

        keywords.addAll(styleKeywords.getOrDefault(styleType, Arrays.asList("质量", "服务")));

        // 根据行业添加关键词
        if (StringUtils.hasText(industry)) {
            Map<String, List<String>> industryKeywords = new HashMap<>();
            industryKeywords.put("电商", Arrays.asList("便捷", "快速", "服务"));
            industryKeywords.put("时尚", Arrays.asList("时尚", "潮流", "设计"));
            industryKeywords.put("3C数码", Arrays.asList("科技", "智能", "性能"));
            industryKeywords.put("家居", Arrays.asList("舒适", "实用", "品质"));
            industryKeywords.put("美妆", Arrays.asList("美丽", "自然", "健康"));
            industryKeywords.put("食品", Arrays.asList("健康", "美味", "安全"));

            keywords.addAll(industryKeywords.getOrDefault(industry, Collections.emptyList()));
        }

        return keywords;
    }

    /**
     * 推荐风格类型
     */
    private String recommendStyleType(String industry) {
        if (!StringUtils.hasText(industry)) {
            return "专业信任型";
        }

        Map<String, String> industryStyleMap = new HashMap<>();
        industryStyleMap.put("电商", "性价比导向型");
        industryStyleMap.put("时尚", "高感知身份型");
        industryStyleMap.put("3C数码", "创新科技型");
        industryStyleMap.put("家居", "情感共鸣型");
        industryStyleMap.put("美妆", "情感共鸣型");
        industryStyleMap.put("食品", "情感共鸣型");

        return industryStyleMap.getOrDefault(industry, "专业信任型");
    }

    /**
     * 推荐目标市场
     */
    private List<String> recommendTargetMarkets(String industry) {
        // 默认推荐主要市场
        return Arrays.asList("美国", "日本", "欧洲");
    }
}
