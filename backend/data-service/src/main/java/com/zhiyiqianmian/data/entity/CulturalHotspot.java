package com.zhiyiqianmian.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 文化热点实体 - 数据层
 */
@Data
@TableName("cultural_hotspot")
public class CulturalHotspot {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String market;

    private String hotspotTitle;

    private String hotspotContent;

    private String hotspotType;

    private String relatedKeywords;

    private String impactLevel;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer isActive;

    private LocalDateTime createdAt;
}
