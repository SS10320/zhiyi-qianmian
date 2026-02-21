package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class OrgInviteResponse {
    private Long orgId;
    private String inviteEmail;
    private String inviteToken;
    private String status;
}

