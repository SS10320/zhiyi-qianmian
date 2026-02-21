package com.zhiyiqianmian.auth.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 简化版“令牌工具类”
 *
 * 说明：
 * - 为了先让认证服务整体跑通，这里不依赖任何第三方 JWT 库，只生成一个带前缀的随机字符串。
 * - 后续如果你希望接入真正的 JWT，可以在不影响外部接口的前提下，重新实现本类内部逻辑。
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.expiration:86400000}")
    private Long expiration; // 目前仅作为占位配置

    /**
     * 生成“令牌”字符串（当前实现：简单随机值）
     */
    public String generateToken(Long userId, String phone) {
        String token = "DEV-TOKEN-" + userId + "-" + UUID.randomUUID();
        log.debug("生成开发环境令牌: userId={}, phone={}, token={}", userId, phone, token);
        return token;
    }

    /**
     * 校验令牌（当前实现：永远返回 true，只做开发占位）
     */
    public boolean validateToken(String token) {
        return token != null && !token.isEmpty();
    }
}
