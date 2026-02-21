package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class OrgCreateRequest {
    private Long ownerUserId;
    private String orgName;
}

