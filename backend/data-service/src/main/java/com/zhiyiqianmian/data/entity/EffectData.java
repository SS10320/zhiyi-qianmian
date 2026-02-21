package com.zhiyiqianmian.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 效果数据实体 - 数据层
 */
@Data
@TableName("effect_data")
public class EffectData {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long brandId;

    private String battlefield;

    private String category;

    private String platform;

    private Integer translationCount;

    private Integer conversionCount;

    private BigDecimal conversionRate;

    private BigDecimal satisfactionScore;

    private Integer feedbackCount;

    private LocalDate dataDate;

    private LocalDateTime createdAt;
}
