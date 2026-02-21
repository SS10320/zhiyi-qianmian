package com.zhiyiqianmian.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 市场数据实体 - 数据层
 */
@Data
@TableName("market_data")
public class MarketData {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String market;

    private String category;

    private String keyword;

    private Integer searchVolume;

    private String trend;

    private BigDecimal trendPercentage;

    private String competitionLevel;

    private LocalDate dataDate;

    private LocalDateTime createdAt;
}
