package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("feature_flag")
public class FeatureFlag {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String flagKey;
    private String flagName;
    private Integer enabled;
    private String strategyType;
    private Integer percent;
    private String userList;
    private String configJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

