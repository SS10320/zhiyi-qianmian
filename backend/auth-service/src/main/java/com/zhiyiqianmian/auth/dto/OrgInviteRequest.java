package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class OrgInviteRequest {
    private Long orgId;
    private Long inviterUserId;
    private String inviteEmail;
}

