package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("value_added_service")
public class ValueAddedService {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String serviceCode;
    private String serviceName;
    private String serviceType;
    private Long priceCents;
    private String currency;
    private String description;
    private Integer deliverSlaHours;
    private Integer status;
    private String configJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

