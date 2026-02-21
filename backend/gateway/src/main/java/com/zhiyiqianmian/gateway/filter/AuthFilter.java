package com.zhiyiqianmian.gateway.filter;

import com.zhiyiqianmian.gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

/**
 * 认证过滤器 - 接入层
 * 负责JWT令牌验证和用户身份认证
 */
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 白名单路径，不需要认证
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/captcha",
            "/api/auth/reset-password",
            "/api/auth/validate",
            "/api/auth/health",
            "/actuator",
            "/health",
            "/gateway/health",
            "/gateway/services",
            "/gateway/routes"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 白名单路径直接放行
        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        // 获取Token
        String token = getToken(request);
        if (!StringUtils.hasText(token)) {
            return unauthorized(exchange.getResponse(), "缺少认证令牌");
        }

        // 验证Token有效性
        if (!jwtUtil.validateToken(token)) {
            log.warn("Token验证失败: path={}", path);
            return unauthorized(exchange.getResponse(), "无效的认证令牌或令牌已过期");
        }

        // 从Token中提取用户信息
        String userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);

        if (!StringUtils.hasText(userId)) {
            log.warn("无法从Token中提取用户ID: path={}", path);
            return unauthorized(exchange.getResponse(), "令牌格式错误");
        }

        // 将用户信息添加到请求头，传递给下游服务
        ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", userId)
                .header("X-User-Name", username != null ? username : "")
                .header("X-Auth-Token", token) // 传递原始token供下游服务使用
                .build();

        log.debug("认证通过: userId={}, username={}, path={}", userId, username, path);
        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    /**
     * 判断是否为白名单路径
     */
    private boolean isWhiteList(String path) {
        return WHITE_LIST.stream().anyMatch(path::startsWith);
    }

    /**
     * 从请求头获取Token
     */
    private String getToken(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }


    /**
     * 返回未授权响应
     */
    private Mono<Void> unauthorized(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        String body = String.format("{\"code\":401,\"message\":\"%s\"}", message);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }

    @Override
    public int getOrder() {
        return -100; // 优先级较高
    }
}
