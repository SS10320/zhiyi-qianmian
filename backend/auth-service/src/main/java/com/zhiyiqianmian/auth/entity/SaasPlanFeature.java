package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("saas_plan_feature")
public class SaasPlanFeature {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String planCode;
    private String featureKey;
    private Integer enabled;
    private LocalDateTime createdAt;
}

