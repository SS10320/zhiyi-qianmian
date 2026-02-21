package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("org_quota_usage")
public class OrgQuotaUsage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orgId;
    private String quotaKey;
    private String period;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Long used;
    private LocalDateTime updatedAt;
}

