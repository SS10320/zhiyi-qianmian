package com.zhiyiqianmian.translation.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.entity.ProfessionalTermLibrary;
import com.zhiyiqianmian.translation.mapper.ProfessionalTermLibraryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 专业信任型战场转译策略
 * 核心：专业权威构建 + 标准合规适配
 */
@Slf4j
@Component
public class ProfessionalBattlefieldStrategy implements BattlefieldStrategy {

    @Autowired
    private ProfessionalTermLibraryMapper termLibraryMapper;

    @Override
    public String getBattlefieldType() {
        return "专业信任型";
    }

    @Override
    public String preprocess(TranslationRequest request, String text) {
        // 应用专业术语库替换
        if (StringUtils.hasText(request.getCategory()) && StringUtils.hasText(request.getTargetMarket())) {
            try {
                List<ProfessionalTermLibrary> terms = termLibraryMapper.selectList(
                        new LambdaQueryWrapper<ProfessionalTermLibrary>()
                                .eq(ProfessionalTermLibrary::getTargetMarket, request.getTargetMarket())
                                .like(ProfessionalTermLibrary::getIndustryField, request.getCategory())
                );

                String processedText = text;
                if (terms != null) {
                    for (ProfessionalTermLibrary term : terms) {
                        processedText = processedText.replace(
                                term.getSourceTerm(),
                                term.getStandardTranslation()
                        );
                    }

                    // 更新使用次数（容错：更新失败不阻断主流程）
                    for (ProfessionalTermLibrary t : terms) {
                        try {
                            t.setUsageCount(t.getUsageCount() + 1);
                            termLibraryMapper.updateById(t);
                        } catch (Exception ignore) {
                            log.warn("专业术语库 usage_count 更新失败，已忽略：id={}", t.getId());
                        }
                    }
                }

                return processedText;
            } catch (Exception e) {
                log.warn("专业术语库查询失败，跳过术语替换：market={}, category={}",
                        request.getTargetMarket(), request.getCategory(), e);
                return text;
            }
        }
        return text;
    }

    @Override
    public String postprocess(TranslationRequest request, String translatedText) {
        // 专业信任型后处理：确保专业术语准确、标准表述规范
        return translatedText;
    }

    @Override
    public String buildPrompt(TranslationRequest request, String text) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的跨境电商本地化与B2C营销文案专家，擅长将专业品类内容转化为具有说服力的产品卖点文案。\n\n");
        prompt.append("原始文本：\n").append(text).append("\n\n");
        prompt.append("目标语言：").append(request.getTargetLang()).append("\n");
        
        if (StringUtils.hasText(request.getTargetMarket())) {
            prompt.append("目标市场：").append(request.getTargetMarket()).append("\n");
        }
        
        prompt.append("战场类型：专业信任型\n");
        prompt.append("核心要求：\n");
        prompt.append("1. 专业术语精准转译，确保零失真，同时用通俗语言解释对用户的实际好处\n");
        prompt.append("2. 将认证、标准、参数转化为提升信任感的卖点表达（如安全、更耐用、更高效）\n");
        prompt.append("3. 语言风格偏专业可靠，但仍需具有电商广告的吸引力，而不是说明书式表述\n");
        prompt.append("4. 强调“解决什么问题”“带来什么提升”，而不仅仅罗列技术指标\n");
        prompt.append("5. 句子简洁有力，可适度加入号召性用语（如“Perfect for…”, “Ideal choice for…”），但保持真实可信\n\n");
        
        if (StringUtils.hasText(request.getCategory())) {
            prompt.append("品类：").append(request.getCategory()).append("\n");
        }
        
        prompt.append("请进行深度文化转译，并输出适合电商详情页/广告位展示的专业信任型文案，只返回最终文案内容：");
        
        return prompt.toString();
    }
}
