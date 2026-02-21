package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_subscription")
public class UserSubscription {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String planCode;
    private String status; // active/expired/cancelled
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer autoRenew;
    private String extraJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

