package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 地域化场景库实体 - 数据层
 */
@Data
@TableName("regional_scene_library")
public class RegionalSceneLibrary {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String sceneType;

    private String targetMarket;

    private String sceneDescription;

    private String applicableCategory;

    private String emotionKeywords;

    private Integer usageCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
