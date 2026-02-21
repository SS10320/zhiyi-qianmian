package com.zhiyiqianmian.translation.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.entity.RegionalSceneLibrary;
import com.zhiyiqianmian.translation.mapper.RegionalSceneLibraryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 场景生活型战场转译策略
 * 核心：生活需求匹配 + 场景情感共鸣
 */
@Slf4j
@Component
public class LifestyleBattlefieldStrategy implements BattlefieldStrategy {

    @Autowired
    private RegionalSceneLibraryMapper sceneLibraryMapper;

    @Override
    public String getBattlefieldType() {
        return "场景生活型";
    }

    @Override
    public String preprocess(TranslationRequest request, String text) {
        // 场景生活型预处理：可以添加场景提示
        return text;
    }

    @Override
    public String postprocess(TranslationRequest request, String translatedText) {
        // 场景生活型后处理：可以融入场景描述
        return translatedText;
    }

    @Override
    public String buildPrompt(TranslationRequest request, String text) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的跨境电商本地化与生活方式文案专家，擅长将生活类产品内容转化为打动人心的场景化广告文案。\n\n");
        prompt.append("原始文本：\n").append(text).append("\n\n");
        prompt.append("目标语言：").append(request.getTargetLang()).append("\n");
        
        if (StringUtils.hasText(request.getTargetMarket())) {
            prompt.append("目标市场：").append(request.getTargetMarket()).append("\n");
            
            // 添加场景描述（容错：表缺失/查询失败不应阻断主流程）
            try {
                List<RegionalSceneLibrary> scenes = sceneLibraryMapper.selectList(
                        new LambdaQueryWrapper<RegionalSceneLibrary>()
                                .eq(RegionalSceneLibrary::getTargetMarket, request.getTargetMarket())
                                .like(RegionalSceneLibrary::getApplicableCategory, request.getCategory() != null ? request.getCategory() : "")
                                .last("LIMIT 3")
                );

                if (scenes != null && !scenes.isEmpty()) {
                    prompt.append("本地生活场景参考：\n");
                    scenes.forEach(scene -> prompt.append("- ").append(scene.getSceneDescription()).append("\n"));
                    prompt.append("\n");
                }
            } catch (Exception e) {
                log.warn("场景库查询失败，跳过本地生活场景参考：market={}, category={}",
                        request.getTargetMarket(), request.getCategory(), e);
            }
        }
        
        prompt.append("战场类型：场景生活型\n");
        prompt.append("核心要求：\n");
        prompt.append("1. 将产品功能与目标市场的典型生活场景深度融合，用画面感强的语言描述“使用前后”的差异\n");
        prompt.append("2. 功能表达具象化，转化为用户可感知的生活体验（如更省时、更舒适、更有仪式感）\n");
        prompt.append("3. 融入温馨、放松、惊喜等情感元素，让文案更像高转化率的生活方式广告\n");
        prompt.append("4. 让用户迅速联想到“这就是我日常会用到的东西”，降低决策成本\n");
        prompt.append("5. 避免堆砌参数，优先采用场景化、故事化表达，可在结尾加入自然的号召性用语\n\n");
        
        if (StringUtils.hasText(request.getCategory())) {
            prompt.append("品类：").append(request.getCategory()).append("\n");
        }
        
        prompt.append("请进行深度文化转译，并输出适合电商详情页/广告banner的场景生活型文案，只返回最终文案内容：");
        
        return prompt.toString();
    }
}
