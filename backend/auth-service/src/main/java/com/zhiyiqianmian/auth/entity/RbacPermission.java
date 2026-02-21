package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("rbac_permission")
public class RbacPermission {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String permKey;
    private String permName;
}

