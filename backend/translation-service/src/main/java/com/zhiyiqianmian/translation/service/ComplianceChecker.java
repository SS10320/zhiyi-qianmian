package com.zhiyiqianmian.translation.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.ComplianceCheckRequest;
import com.zhiyiqianmian.translation.dto.ComplianceCheckResponse;
import com.zhiyiqianmian.translation.entity.ComplianceCheckRecord;
import com.zhiyiqianmian.translation.entity.ComplianceRule;
import com.zhiyiqianmian.translation.entity.ComplianceViolationCase;
import com.zhiyiqianmian.translation.mapper.ComplianceCheckRecordMapper;
import com.zhiyiqianmian.translation.mapper.ComplianceRuleMapper;
import com.zhiyiqianmian.translation.mapper.ComplianceViolationCaseMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 合规校验器 - 核心服务层
 * 实现敏感词过滤和违规检测
 */
@Slf4j
@Service
public class ComplianceChecker {

    @Autowired
    private ComplianceRuleMapper complianceRuleMapper;

    @Autowired
    private ComplianceCheckRecordMapper checkRecordMapper;

    @Autowired
    private ComplianceViolationCaseMapper violationCaseMapper;

    @Autowired
    private SensitiveWordFilter sensitiveWordFilter;

    /**
     * 合规校验
     */
    @Transactional
    public ComplianceCheckResponse checkCompliance(ComplianceCheckRequest request) {
        log.info("开始合规校验: market={}, category={}", request.getMarket(), request.getCategory());

        // 1. 加载合规规则
        List<ComplianceRule> rules = loadComplianceRules(request.getMarket(), request.getCategory());

        // 2. 构建敏感词过滤器
        sensitiveWordFilter.buildTrie(rules);

        // 3. 检测违规
        ComplianceCheckResponse response = detectViolations(request.getText(), rules);

        // 4. 计算合规评分
        calculateComplianceScore(response, rules);

        // 5. 生成修复建议
        generateFixSuggestion(response);

        // 6. 保存校验记录
        saveCheckRecord(request, response);

        // 7. 保存违规案例
        if (!response.getViolations().isEmpty()) {
            saveViolationCases(response.getViolations(), request);
        }

        log.info("合规校验完成: isCompliant={}, score={}", response.getIsCompliant(), response.getComplianceScore());
        return response;
    }

    /**
     * 加载合规规则
     */
    private List<ComplianceRule> loadComplianceRules(String market, String category) {
        LambdaQueryWrapper<ComplianceRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ComplianceRule::getTargetMarket, market)
                .eq(ComplianceRule::getCategory, category)
                .eq(ComplianceRule::getIsActive, 1)
                .and(w -> w.isNull(ComplianceRule::getEffectiveDate)
                        .or()
                        .le(ComplianceRule::getEffectiveDate, LocalDate.now()))
                .and(w -> w.isNull(ComplianceRule::getExpiryDate)
                        .or()
                        .ge(ComplianceRule::getExpiryDate, LocalDate.now()))
                .orderByDesc(ComplianceRule::getPriority);

        return complianceRuleMapper.selectList(wrapper);
    }

    /**
     * 检测违规
     */
    private ComplianceCheckResponse detectViolations(String text, List<ComplianceRule> rules) {
        ComplianceCheckResponse response = new ComplianceCheckResponse();
        response.setViolations(new ArrayList<>());
        response.setWarnings(new ArrayList<>());

        if (!StringUtils.hasText(text)) {
            response.setIsCompliant(true);
            response.setComplianceScore(100);
            return response;
        }

        // 检测禁用词
        List<ComplianceRule> forbiddenRules = rules.stream()
                .filter(r -> "forbidden_word".equals(r.getRuleType()))
                .collect(Collectors.toList());

        for (ComplianceRule rule : forbiddenRules) {
            if (text.contains(rule.getRuleContent())) {
                ComplianceCheckResponse.Violation violation = new ComplianceCheckResponse.Violation();
                violation.setType("forbidden_word");
                violation.setViolatedText(rule.getRuleContent());
                violation.setRuleId(rule.getId());
                violation.setRuleCode(rule.getRuleCode());
                violation.setSeverity(rule.getSeverity());
                violation.setReason(rule.getDescription());
                violation.setSuggestion("建议替换为: " + (StringUtils.hasText(rule.getReplacementTerm()) ? rule.getReplacementTerm() : "合规表述"));
                violation.setReplacementTerm(rule.getReplacementTerm());
                violation.setRegulationSource(rule.getRegulationSource());

                // 计算位置
                int index = text.indexOf(rule.getRuleContent());
                violation.setPosition(Arrays.asList(index, index + rule.getRuleContent().length()));

                response.getViolations().add(violation);
            }
        }

        // 检测限制词
        List<ComplianceRule> restrictedRules = rules.stream()
                .filter(r -> "restricted_word".equals(r.getRuleType()))
                .collect(Collectors.toList());

        for (ComplianceRule rule : restrictedRules) {
            if (text.contains(rule.getRuleContent())) {
                ComplianceCheckResponse.Warning warning = new ComplianceCheckResponse.Warning();
                warning.setType("restricted_word");
                warning.setText(rule.getRuleContent());
                warning.setMessage(rule.getDescription());
                warning.setSuggestion(rule.getReplacementTerm());
                response.getWarnings().add(warning);
            }
        }

        // 检测要求词缺失
        List<ComplianceRule> requiredRules = rules.stream()
                .filter(r -> "required_word".equals(r.getRuleType()))
                .collect(Collectors.toList());

        for (ComplianceRule rule : requiredRules) {
            if (!text.contains(rule.getRuleContent())) {
                ComplianceCheckResponse.Violation violation = new ComplianceCheckResponse.Violation();
                violation.setType("required_word_missing");
                violation.setRuleId(rule.getId());
                violation.setRuleCode(rule.getRuleCode());
                violation.setSeverity(rule.getSeverity());
                violation.setReason(rule.getDescription());
                violation.setSuggestion("必须包含: " + rule.getRuleContent());
                violation.setRegulationSource(rule.getRegulationSource());
                response.getViolations().add(violation);
            }
        }

        // 判断是否合规
        boolean isCompliant = response.getViolations().isEmpty() || 
                response.getViolations().stream().noneMatch(v -> "high".equals(v.getSeverity()));
        response.setIsCompliant(isCompliant);

        return response;
    }

    /**
     * 计算合规评分
     */
    private void calculateComplianceScore(ComplianceCheckResponse response, List<ComplianceRule> rules) {
        int score = 100;

        // 禁用词违规：-50分/个
        long forbiddenCount = response.getViolations().stream()
                .filter(v -> "forbidden_word".equals(v.getType()) && "high".equals(v.getSeverity()))
                .count();
        score -= (int) (forbiddenCount * 50);

        // 限制词违规：-20分/个
        long restrictedCount = response.getViolations().stream()
                .filter(v -> "forbidden_word".equals(v.getType()) && "medium".equals(v.getSeverity()))
                .count();
        score -= (int) (restrictedCount * 20);

        // 要求词缺失：-10分/个
        long requiredMissingCount = response.getViolations().stream()
                .filter(v -> "required_word_missing".equals(v.getType()))
                .count();
        score -= (int) (requiredMissingCount * 10);

        // 警告：-5分/个
        score -= response.getWarnings().size() * 5;

        score = Math.max(0, score);
        response.setComplianceScore(score);

        // 设置合规等级
        if (score >= 90) {
            response.setComplianceLevel("完全合规");
        } else if (score >= 70) {
            response.setComplianceLevel("基本合规");
        } else if (score >= 50) {
            response.setComplianceLevel("部分违规");
        } else {
            response.setComplianceLevel("严重违规");
        }
    }

    /**
     * 生成修复建议
     */
    private void generateFixSuggestion(ComplianceCheckResponse response) {
        if (response.getViolations().isEmpty() && response.getWarnings().isEmpty()) {
            response.setFixSuggestion("内容完全合规，无需修改");
            return;
        }

        StringBuilder suggestion = new StringBuilder();
        suggestion.append("修复建议：\n");

        // 违规修复建议
        if (!response.getViolations().isEmpty()) {
            suggestion.append("1. 违规问题：\n");
            for (int i = 0; i < response.getViolations().size(); i++) {
                ComplianceCheckResponse.Violation v = response.getViolations().get(i);
                suggestion.append(String.format("   %d. [%s] %s -> %s\n", 
                        i + 1, v.getSeverity(), v.getViolatedText(), 
                        StringUtils.hasText(v.getReplacementTerm()) ? v.getReplacementTerm() : "合规表述"));
            }
        }

        // 警告建议
        if (!response.getWarnings().isEmpty()) {
            suggestion.append("2. 警告信息：\n");
            for (int i = 0; i < response.getWarnings().size(); i++) {
                ComplianceCheckResponse.Warning w = response.getWarnings().get(i);
                suggestion.append(String.format("   %d. %s: %s\n", i + 1, w.getText(), w.getMessage()));
            }
        }

        response.setFixSuggestion(suggestion.toString());
    }

    /**
     * 保存校验记录
     */
    private void saveCheckRecord(ComplianceCheckRequest request, ComplianceCheckResponse response) {
        ComplianceCheckRecord record = new ComplianceCheckRecord();
        record.setUserId(request.getBrandId() != null ? request.getBrandId() : null); // 简化处理
        record.setBrandId(request.getBrandId());
        record.setTextContent(request.getText());
        record.setMarket(request.getMarket());
        record.setCategory(request.getCategory());
        record.setPlatform(request.getPlatform());
        record.setIsCompliant(response.getIsCompliant() ? 1 : 0);
        record.setComplianceScore(response.getComplianceScore());
        record.setViolationCount(response.getViolations().size());
        record.setWarningCount(response.getWarnings().size());
        record.setCheckResult(JSON.toJSONString(response));
        record.setCheckedAt(LocalDateTime.now());
        checkRecordMapper.insert(record);
    }

    /**
     * 保存违规案例
     */
    private void saveViolationCases(List<ComplianceCheckResponse.Violation> violations, ComplianceCheckRequest request) {
        for (ComplianceCheckResponse.Violation violation : violations) {
            ComplianceViolationCase violationCase = new ComplianceViolationCase();
            violationCase.setRuleId(violation.getRuleId());
            violationCase.setViolationText(violation.getViolatedText());
            violationCase.setViolationContext(request.getText());
            violationCase.setSuggestedFix(violation.getSuggestion());
            violationCase.setStatus(0);
            violationCase.setCreatedAt(LocalDateTime.now());
            violationCaseMapper.insert(violationCase);
        }
    }

    /**
     * 批量校验
     */
    public List<ComplianceCheckResponse> batchCheck(List<ComplianceCheckRequest> requests) {
        return requests.stream()
                .map(this::checkCompliance)
                .collect(Collectors.toList());
    }
}
