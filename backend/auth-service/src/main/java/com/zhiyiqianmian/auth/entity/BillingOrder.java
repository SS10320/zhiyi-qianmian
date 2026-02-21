package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("billing_order")
public class BillingOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long orgId;
    private Long userId;
    private String bizType;
    private String bizRef;
    private Long amountCents;
    private String currency;
    private String channel;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}

