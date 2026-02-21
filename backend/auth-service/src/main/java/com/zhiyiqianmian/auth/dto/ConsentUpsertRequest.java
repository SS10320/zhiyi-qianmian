package com.zhiyiqianmian.auth.dto;

import lombok.Data;

/**
 * 同意记录写入请求
 */
@Data
public class ConsentUpsertRequest {
    private String consentType;     // cross_border_transfer 等
    private String consentVersion;  // 文档版本
    private Boolean granted;        // true/false
    private String market;          // EU/US/CN...
}

