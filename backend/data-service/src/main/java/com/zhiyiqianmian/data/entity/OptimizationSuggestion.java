package com.zhiyiqianmian.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 优化建议实体 - 数据层
 */
@Data
@TableName("optimization_suggestion")
public class OptimizationSuggestion {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long brandId;

    private String suggestionType;  // market/competitor/effect

    private String suggestionCategory;

    private String title;

    private String content;

    private Integer priority;

    /**
     * 状态：0-未读，1-已读，2-已采纳
     */
    private Integer status;

    /**
     * 相关数据（JSON格式）
     */
    private String relatedData;

    private LocalDateTime createdAt;

    private LocalDateTime readAt;
}
