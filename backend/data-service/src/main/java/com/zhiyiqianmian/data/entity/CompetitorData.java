package com.zhiyiqianmian.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 竞品数据实体 - 数据层
 */
@Data
@TableName("competitor_data")
public class CompetitorData {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String competitorName;

    private String category;

    private String platform;

    private String market;

    /**
     * 关键词策略（JSON格式）
     */
    private String keywordStrategy;

    private BigDecimal priceMin;

    private BigDecimal priceMax;

    private BigDecimal rating;

    private Integer reviewCount;

    private Integer salesRank;

    private String battlefieldType;

    private LocalDateTime updateTime;

    private LocalDateTime createdAt;
}
