package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业术语库实体 - 数据层
 */
@Data
@TableName("professional_term_library")
public class ProfessionalTermLibrary {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String sourceTerm;

    private String industryField;

    private String targetMarket;

    private String standardTranslation;

    private String industryStandard;

    private String parameterRequirement;

    private Integer usageCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
