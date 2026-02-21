package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 战场分类映射实体 - 数据层
 */
@Data
@TableName("battlefield_category_mapping")
public class BattlefieldCategoryMapping {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String category;

    private String battlefieldType;

    private Integer priority;

    private String description;

    private LocalDateTime createdAt;
}
