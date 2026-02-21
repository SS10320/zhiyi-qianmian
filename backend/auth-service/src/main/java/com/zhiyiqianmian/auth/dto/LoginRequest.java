package com.zhiyiqianmian.auth.dto;

import lombok.Data;

/**
 * 登录请求DTO（支持手机号登录）
 */
@Data
public class LoginRequest {
    /**
     * 手机号（登录账号）
     */
    private String phone;

    /**
     * 密码
     */
    private String password;

    /**
     * 图形验证码ID（防刷）
     */
    private String captchaId;

    /**
     * 图形验证码（防刷）
     */
    private String captchaCode;
}
