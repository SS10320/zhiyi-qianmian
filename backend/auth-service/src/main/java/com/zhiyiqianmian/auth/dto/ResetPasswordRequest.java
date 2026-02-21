package com.zhiyiqianmian.auth.dto;

import lombok.Data;

/**
 * 密码重置请求DTO
 */
@Data
public class ResetPasswordRequest {
    /**
     * 手机号
     */
    private String phone;

    /**
     * 旧密码（用于登录后/已知旧密码场景）
     */
    private String oldPassword;

    /**
     * 新密码
     */
    private String newPassword;

    /**
     * 图形验证码ID（用于防刷）
     */
    private String captchaId;

    /**
     * 图形验证码
     */
    private String captchaCode;
}
