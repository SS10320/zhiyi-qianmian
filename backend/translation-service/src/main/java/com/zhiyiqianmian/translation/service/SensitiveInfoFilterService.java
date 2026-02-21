package com.zhiyiqianmian.translation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.SensitiveFilterRequest;
import com.zhiyiqianmian.translation.dto.SensitiveFilterResponse;
import com.zhiyiqianmian.translation.entity.ComplianceRule;
import com.zhiyiqianmian.translation.mapper.ComplianceRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 敏感信息过滤（PII + 合规敏感词）- 核心服务层
 *
 * MVP：检测并可选输出脱敏文本（不做持久化）
 */
@Service
@RequiredArgsConstructor
public class SensitiveInfoFilterService {

    private final SensitiveWordFilter sensitiveWordFilter;
    private final ComplianceRuleMapper complianceRuleMapper;

    // Email（宽松）
    private static final Pattern EMAIL = Pattern.compile("(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b");
    // Phone（尽量兼容国际格式 + 常见中国手机号）
    private static final Pattern PHONE = Pattern.compile("\\b(\\+?\\d{1,3}[-\\s]?)?(\\d{3,4}[-\\s]?)?\\d{7,11}\\b");
    // 中国身份证（15或18位，含X）
    private static final Pattern IDCARD_CN = Pattern.compile("\\b\\d{15}\\b|\\b\\d{17}[0-9Xx]\\b");
    // Address（弱规则：出现“地址/收货/街/路/号”等关键词的片段）
    private static final Pattern ADDRESS_HINT = Pattern.compile("(地址|收货|街|路|大道|号|小区|楼|室)\\S{0,30}");

    public SensitiveFilterResponse filter(SensitiveFilterRequest req) {
        if (req == null || !StringUtils.hasText(req.getText())) {
            SensitiveFilterResponse empty = new SensitiveFilterResponse();
            empty.setHasSensitive(false);
            empty.setMaskedText(req != null && Boolean.TRUE.equals(req.getReturnMaskedText()) ? "" : null);
            empty.setHits(new ArrayList<>());
            return empty;
        }

        String text = req.getText();
        boolean includeCompliance = Boolean.TRUE.equals(req.getIncludeComplianceSensitiveWords());
        boolean returnMasked = Boolean.TRUE.equals(req.getReturnMaskedText());

        List<SensitiveFilterResponse.Hit> hits = new ArrayList<>();

        // 1) PII 检测
        collectRegexHits(hits, "pii_email", EMAIL, text, "建议移除邮箱或用占位符替换（如 user@example.com -> [EMAIL]）");
        collectRegexHits(hits, "pii_phone", PHONE, text, "建议移除手机号/电话或用占位符替换（如 138****0000 -> [PHONE]）");
        collectRegexHits(hits, "pii_idcard", IDCARD_CN, text, "建议移除证件号或用占位符替换（如 -> [ID]）");
        collectRegexHits(hits, "pii_address", ADDRESS_HINT, text, "建议移除收货地址等信息或用占位符替换（如 -> [ADDRESS]）");

        // 2) 合规敏感词（Trie）
        if (includeCompliance) {
            if (!StringUtils.hasText(req.getMarket()) || !StringUtils.hasText(req.getCategory())) {
                throw new RuntimeException("includeComplianceSensitiveWords=true 需要提供 market 与 category");
            }
            List<ComplianceRule> rules = complianceRuleMapper.selectList(
                    new LambdaQueryWrapper<ComplianceRule>()
                            .eq(ComplianceRule::getTargetMarket, req.getMarket())
                            .eq(ComplianceRule::getCategory, req.getCategory())
                            .eq(ComplianceRule::getIsActive, 1)
            );
            sensitiveWordFilter.buildTrie(rules);
            List<SensitiveWordFilter.MatchResult> ms = sensitiveWordFilter.findSensitiveWords(text);
            for (SensitiveWordFilter.MatchResult m : ms) {
                SensitiveFilterResponse.Hit h = new SensitiveFilterResponse.Hit();
                h.setType("compliance_word");
                h.setMatchedText(m.getMatchedText());
                h.setStart(m.getStart());
                h.setEnd(m.getEnd());
                if (m.getRule() != null) {
                    h.setRuleCode(m.getRule().getRuleCode());
                    h.setSeverity(m.getRule().getSeverity());
                    h.setSuggestion(StringUtils.hasText(m.getRule().getReplacementTerm())
                            ? ("建议替换为：" + m.getRule().getReplacementTerm())
                            : "建议替换为合规表述");
                } else {
                    h.setSuggestion("建议替换为合规表述");
                }
                hits.add(h);
            }
        }

        // 排序（按 start）
        hits.sort(Comparator.comparing(h -> h.getStart() == null ? Integer.MAX_VALUE : h.getStart()));

        SensitiveFilterResponse resp = new SensitiveFilterResponse();
        resp.setHits(hits);
        resp.setHasSensitive(!hits.isEmpty());
        if (returnMasked) {
            resp.setMaskedText(applyMasking(text, hits));
        }
        return resp;
    }

    private void collectRegexHits(List<SensitiveFilterResponse.Hit> hits, String type, Pattern p, String text, String suggestion) {
        Matcher m = p.matcher(text);
        while (m.find()) {
            String matched = m.group();
            if (!StringUtils.hasText(matched)) continue;
            SensitiveFilterResponse.Hit h = new SensitiveFilterResponse.Hit();
            h.setType(type);
            h.setMatchedText(matched);
            h.setStart(m.start());
            h.setEnd(m.end());
            h.setSuggestion(suggestion);
            hits.add(h);
        }
    }

    private String applyMasking(String text, List<SensitiveFilterResponse.Hit> hits) {
        if (hits == null || hits.isEmpty()) return text;
        StringBuilder sb = new StringBuilder(text);
        // 从后往前替换，避免索引偏移
        for (int i = hits.size() - 1; i >= 0; i--) {
            SensitiveFilterResponse.Hit h = hits.get(i);
            if (h.getStart() == null || h.getEnd() == null) continue;
            if (h.getStart() < 0 || h.getEnd() > sb.length() || h.getStart() >= h.getEnd()) continue;
            String repl = switch (h.getType()) {
                case "pii_email" -> "[EMAIL]";
                case "pii_phone" -> "[PHONE]";
                case "pii_idcard" -> "[ID]";
                case "pii_address" -> "[ADDRESS]";
                case "compliance_word" -> "[COMPLIANCE_WORD]";
                default -> "[SENSITIVE]";
            };
            sb.replace(h.getStart(), h.getEnd(), repl);
        }
        return sb.toString();
    }
}

