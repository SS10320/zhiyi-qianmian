package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("rbac_role")
public class RbacRole {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orgId;
    private String roleCode;
    private String roleName;
    private LocalDateTime createdAt;
}

