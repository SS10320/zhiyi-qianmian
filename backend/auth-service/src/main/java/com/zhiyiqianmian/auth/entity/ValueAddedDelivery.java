package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("value_added_delivery")
public class ValueAddedDelivery {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String status; // pending/running/success/failed
    private String resultPayloadJson;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private LocalDateTime createdAt;
}

