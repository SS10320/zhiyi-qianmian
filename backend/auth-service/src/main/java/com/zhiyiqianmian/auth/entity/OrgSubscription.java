package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("org_subscription")
public class OrgSubscription {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orgId;
    private String planCode;
    private String status;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer autoRenew;
    private String extraJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

