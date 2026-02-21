package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("rbac_role_permission")
public class RbacRolePermission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long roleId;
    private String permKey;
}

