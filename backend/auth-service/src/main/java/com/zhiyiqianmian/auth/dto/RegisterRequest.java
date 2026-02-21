package com.zhiyiqianmian.auth.dto;

import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterRequest {
    /**
     * 手机号（必填）
     */
    private String phone;

    /**
     * 密码（必填）
     */
    private String password;

    /**
     * 图形验证码ID（必填，防刷）
     */
    private String captchaId;

    /**
     * 图形验证码（必填，防刷）
     */
    private String captchaCode;

    /**
     * 用户名（可选）
     */
    private String username;

    /**
     * 邮箱（可选）
     */
    private String email;

    /**
     * 是否同意用户协议（必填）
     */
    private Boolean agreedTerms;

    /**
     * 是否同意隐私政策（必填）
     */
    private Boolean agreedPrivacy;
}
