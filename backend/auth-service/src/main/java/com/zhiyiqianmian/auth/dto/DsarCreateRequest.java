package com.zhiyiqianmian.auth.dto;

import lombok.Data;

/**
 * DSAR 请求创建
 */
@Data
public class DsarCreateRequest {
    private String requestType; // export/delete/access/opt_out
    private String market;      // EU/US...
    private String reason;
}

