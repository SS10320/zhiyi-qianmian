package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class OrgJoinRequest {
    private String inviteToken;
    private Long userId;
}

