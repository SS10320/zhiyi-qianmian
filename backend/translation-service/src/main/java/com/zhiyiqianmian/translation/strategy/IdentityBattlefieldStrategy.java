package com.zhiyiqianmian.translation.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.entity.SubcultureSemanticLibrary;
import com.zhiyiqianmian.translation.mapper.SubcultureSemanticLibraryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 高感知身份型战场转译策略
 * 核心：身份符号传递 + 亚文化共鸣
 */
@Slf4j
@Component
public class IdentityBattlefieldStrategy implements BattlefieldStrategy {

    @Autowired
    private SubcultureSemanticLibraryMapper semanticLibraryMapper;

    @Override
    public String getBattlefieldType() {
        return "高感知身份型";
    }

    @Override
    public String preprocess(TranslationRequest request, String text) {
        // 应用亚文化语义库替换
        if (StringUtils.hasText(request.getTargetMarket())) {
            List<SubcultureSemanticLibrary> semantics = semanticLibraryMapper.selectList(
                    new LambdaQueryWrapper<SubcultureSemanticLibrary>()
                            .eq(SubcultureSemanticLibrary::getTargetMarket, request.getTargetMarket())
                            .eq(SubcultureSemanticLibrary::getIsForbidden, 0)
            );

            String processedText = text;
            for (SubcultureSemanticLibrary semantic : semantics) {
                // 替换源词汇为转译结果
                processedText = processedText.replace(
                        semantic.getSourceTerm(),
                        semantic.getTranslatedTerm()
                );
            }

            // 更新使用次数
            semantics.forEach(s -> {
                s.setUsageCount(s.getUsageCount() + 1);
                semanticLibraryMapper.updateById(s);
            });

            return processedText;
        }
        return text;
    }

    @Override
    public String postprocess(TranslationRequest request, String translatedText) {
        // 高感知身份型后处理：强化身份符号和圈层语言
        // 可以添加圈层标签、话题标签等
        return translatedText;
    }

    @Override
    public String buildPrompt(TranslationRequest request, String text) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的跨境电商本地化与品牌调性文案专家，擅长为潮流品类创作具有圈层感与话题性的广告文案。\n\n");
        prompt.append("原始文本：\n").append(text).append("\n\n");
        prompt.append("目标语言：").append(request.getTargetLang()).append("\n");
        
        if (StringUtils.hasText(request.getTargetMarket())) {
            prompt.append("目标市场：").append(request.getTargetMarket()).append("\n");
        }
        
        prompt.append("战场类型：高感知身份型\n");
        prompt.append("核心要求：\n");
        prompt.append("1. 精准传递品牌身份符号，减少冰冷的功能描述，多用场景与情绪\n");
        prompt.append("2. 深度适配目标市场的亚文化圈层语言（如街头、二次元、户外玩家等），但避免攻击性或歧视性表达\n");
        prompt.append("3. 可以融入本地流行说法、轻松幽默表达和适度的网络语，让文案更像社交平台/广告投放文案\n");
        prompt.append("4. 强化身份表达与情感共鸣，让用户觉得“这是为我而设计”的产品\n");
        prompt.append("5. 适合社交媒体广告与站外投放，具备话题性和可分享性，可自然加入温和的号召性用语\n\n");
        
        if (StringUtils.hasText(request.getBrandStyle())) {
            prompt.append("品牌风格：").append(request.getBrandStyle()).append("\n");
        }
        
        prompt.append("请进行深度文化转译，并生成适合电商广告与社交媒体推广的高感知身份型文案，只返回最终文案内容：");
        
        return prompt.toString();
    }
}
