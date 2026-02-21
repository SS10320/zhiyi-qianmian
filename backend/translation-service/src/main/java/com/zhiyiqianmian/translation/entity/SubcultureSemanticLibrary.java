package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 亚文化语义库实体 - 数据层
 */
@Data
@TableName("subculture_semantic_library")
public class SubcultureSemanticLibrary {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String sourceTerm;

    private String targetMarket;

    private String subcultureType;

    private String translatedTerm;

    private String usageScenario;

    private Integer isForbidden;

    private String forbiddenReason;

    private Integer usageCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
