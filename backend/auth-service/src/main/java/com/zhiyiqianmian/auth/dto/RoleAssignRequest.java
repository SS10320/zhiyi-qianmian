package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class RoleAssignRequest {
    private Long orgId;
    private Long operatorUserId;
    private Long targetUserId;
    private String roleCode; // owner/admin/member/viewer
}

