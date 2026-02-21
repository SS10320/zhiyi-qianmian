package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 违规案例实体 - 数据层
 */
@Data
@TableName("compliance_violation_case")
public class ComplianceViolationCase {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long ruleId;

    private String violationText;

    private String violationContext;

    private String suggestedFix;

    private Long userId;

    /**
     * 状态：0-待处理，1-已处理，2-已忽略
     */
    private Integer status;

    private LocalDateTime createdAt;
}
