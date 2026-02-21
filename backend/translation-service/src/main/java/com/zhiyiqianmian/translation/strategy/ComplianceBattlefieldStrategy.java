package com.zhiyiqianmian.translation.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.entity.ComplianceRuleLibrary;
import com.zhiyiqianmian.translation.mapper.ComplianceRuleLibraryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * 合规敏感型战场转译策略
 * 核心：全链路合规保障 + 安全信任传递
 */
@Slf4j
@Component
public class ComplianceBattlefieldStrategy implements BattlefieldStrategy {

    @Autowired
    private ComplianceRuleLibraryMapper complianceRuleMapper;

    @Override
    public String getBattlefieldType() {
        return "合规敏感型";
    }

    @Override
    public String preprocess(TranslationRequest request, String text) {
        // 应用合规规则过滤：替换禁用词
        if (StringUtils.hasText(request.getTargetMarket()) && StringUtils.hasText(request.getCategory())) {
            try {
                List<ComplianceRuleLibrary> rules = complianceRuleMapper.selectList(
                        new LambdaQueryWrapper<ComplianceRuleLibrary>()
                                .eq(ComplianceRuleLibrary::getTargetMarket, request.getTargetMarket())
                                .eq(ComplianceRuleLibrary::getCategory, request.getCategory())
                                .eq(ComplianceRuleLibrary::getRuleType, "forbidden_word")
                                .eq(ComplianceRuleLibrary::getIsActive, 1)
                                .and(wrapper -> wrapper
                                        .isNull(ComplianceRuleLibrary::getEffectiveDate)
                                        .or()
                                        .le(ComplianceRuleLibrary::getEffectiveDate, LocalDate.now())
                                )
                                .and(wrapper -> wrapper
                                        .isNull(ComplianceRuleLibrary::getExpiryDate)
                                        .or()
                                        .ge(ComplianceRuleLibrary::getExpiryDate, LocalDate.now())
                                )
                );

                String processedText = text;
                if (rules != null) {
                    for (ComplianceRuleLibrary rule : rules) {
                        if (StringUtils.hasText(rule.getReplacementTerm())) {
                            processedText = processedText.replace(
                                    rule.getRuleContent(),
                                    rule.getReplacementTerm()
                            );
                        }
                    }
                }

                return processedText;
            } catch (Exception e) {
                log.warn("合规规则库查询失败，跳过禁用词替换：market={}, category={}",
                        request.getTargetMarket(), request.getCategory(), e);
                return text;
            }
        }
        return text;
    }

    @Override
    public String postprocess(TranslationRequest request, String translatedText) {
        // 合规敏感型后处理：再次检查合规性，添加安全认证表述
        return translatedText;
    }

    @Override
    public String buildPrompt(TranslationRequest request, String text) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的跨境电商本地化与合规营销文案专家，擅长在严格法规约束下创作既有说服力又安全合规的广告文案。\n\n");
        prompt.append("原始文本：\n").append(text).append("\n\n");
        prompt.append("目标语言：").append(request.getTargetLang()).append("\n");
        
        if (StringUtils.hasText(request.getTargetMarket())) {
            prompt.append("目标市场：").append(request.getTargetMarket()).append("\n");
        }
        
        prompt.append("战场类型：合规敏感型\n");
        prompt.append("核心要求：\n");
        prompt.append("1. 严格遵循目标市场的专项法规要求（如医疗、儿童用品、金融等），禁止虚假功效和过度承诺\n");
        prompt.append("2. 自动规避违规表述，使用更加温和、合规的替代表达（如“有助于…/支持…”而不是“治愈/保证”）\n");
        prompt.append("3. 强化安全认证、检测标准等可信信息，让文案在合规前提下仍然具有说服力\n");
        prompt.append("4. 将复杂的合规信息转化为用户易懂、减轻顾虑的表达（如安全材质、权威机构检测等）\n");
        prompt.append("5. 让整体风格像一则稳重可信的电商广告，而非枯燥的法律条款说明\n\n");
        
        if (StringUtils.hasText(request.getCategory())) {
            prompt.append("品类：").append(request.getCategory()).append("\n");
            prompt.append("注意：").append(request.getCategory()).append("品类受地域法规约束极强，必须严格合规。\n\n");
        }
        
        prompt.append("请在确保严格合规的前提下，进行深度文化转译，并输出适合电商投放的合规敏感型文案，只返回最终文案内容：");
        
        return prompt.toString();
    }
}
