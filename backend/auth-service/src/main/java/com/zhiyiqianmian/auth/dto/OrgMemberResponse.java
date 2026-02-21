package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class OrgMemberResponse {
    private Long orgId;
    private Long userId;
    private String memberStatus;
    private String roles; // 逗号分隔（MVP）
}

