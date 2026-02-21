package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 合规校验记录实体 - 数据层
 */
@Data
@TableName("compliance_check_record")
public class ComplianceCheckRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long brandId;

    private String textContent;

    private String market;

    private String category;

    private String platform;

    /**
     * 是否合规：0-否，1-是
     */
    private Integer isCompliant;

    /**
     * 合规评分（0-100）
     */
    private Integer complianceScore;

    private Integer violationCount;

    private Integer warningCount;

    /**
     * 校验结果详情（JSON格式）
     */
    private String checkResult;

    private LocalDateTime checkedAt;
}
