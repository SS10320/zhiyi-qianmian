package com.zhiyiqianmian.auth.dto;

import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponse {
    /**
     * JWT Token
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 用户名（可选）
     */
    private String username;

    /**
     * Token过期时间（毫秒）
     */
    private Long expiration;
}
