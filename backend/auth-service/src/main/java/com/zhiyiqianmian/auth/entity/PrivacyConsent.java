package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 隐私同意记录 - 数据层
 */
@Data
@TableName("privacy_consent")
public class PrivacyConsent {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String consentType;

    private String consentVersion;

    private Integer isGranted;

    private LocalDateTime grantedAt;

    private LocalDateTime revokedAt;

    private String source;

    private String ip;

    private String userAgent;

    private String extraJson;
}

