package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 合规规则实体 - 数据层
 */
@Data
@TableName("compliance_rule_library")
public class ComplianceRule {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String ruleCode;

    private String targetMarket;

    private String category;

    private String ruleType;  // forbidden_word/restricted_word/required_word/certification

    private String ruleContent;

    private String replacementTerm;

    private String regulationSource;

    private String severity;  // high/medium/low

    private String description;

    private String exampleViolation;

    private String exampleCompliant;

    private Integer priority;

    private LocalDate effectiveDate;

    private LocalDate expiryDate;

    private Integer isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
