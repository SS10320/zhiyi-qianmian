package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.common.result.Result;
import com.zhiyiqianmian.auth.dto.LoginRequest;
import com.zhiyiqianmian.auth.dto.LoginResponse;
import com.zhiyiqianmian.auth.dto.RegisterRequest;
import com.zhiyiqianmian.auth.dto.ResetPasswordRequest;
import com.zhiyiqianmian.auth.exception.BusinessException;
import com.zhiyiqianmian.auth.service.AuthService;
import com.zhiyiqianmian.auth.service.CaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CaptchaService captchaService;

    /**
     * 用户登录（仅密码）
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        log.info("用户登录请求: phone={}", request.getPhone());
        try {
            LoginResponse response = authService.login(request);
            return Result.success(response);
        } catch (RuntimeException e) {
            log.error("登录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<Result<?>> register(@RequestBody RegisterRequest request) {
        log.info("用户注册请求: phone={}", request.getPhone());
        try {
            authService.register(request);
            return ResponseEntity.ok(Result.success("注册成功"));
        } catch (BusinessException e) {
            log.warn("注册失败（业务错误）: {}", e.getMessage());
            HttpStatus status = HttpStatus.valueOf(e.getHttpStatus());
            return ResponseEntity.status(status).body(Result.error(e.getHttpStatus(), e.getMessage()));
        } catch (RuntimeException e) {
            log.error("注册失败（系统错误）: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error(500, e.getMessage()));
        }
    }


    /**
     * 验证Token
     */
    @GetMapping("/validate")
    public Result<?> validateToken(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null) {
            return Result.error("Token不能为空");
        }
        boolean valid = authService.validateToken(token);
        return Result.success(valid);
    }

    /**
     * 修改/重置密码（无短信：旧密码 + 图形验证码）
     */
    @PostMapping("/reset-password")
    public Result<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        log.info("密码重置请求: phone={}", request.getPhone());
        try {
            authService.resetPassword(
                request.getPhone(),
                request.getOldPassword(),
                request.getNewPassword(),
                request.getCaptchaId(),
                request.getCaptchaCode()
            );
            return Result.success("密码修改成功，请使用新密码登录");
        } catch (RuntimeException e) {
            log.error("密码重置失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 生成图形验证码
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> generateCaptcha() {
        try {
            log.info("收到验证码生成请求");
            
            // 检查 CaptchaService 是否正常初始化
            if (captchaService == null) {
                log.error("CaptchaService 未初始化");
                return Result.error("验证码服务未初始化，请检查服务配置");
            }
            
            CaptchaService.CaptchaResult result = captchaService.generateCaptcha();
            
            if (result == null) {
                log.error("验证码生成结果为空");
                return Result.error("验证码生成失败，请稍后重试");
            }
            
            if (result.getCaptchaId() == null || result.getCaptchaId().isEmpty()) {
                log.error("验证码ID为空");
                return Result.error("验证码生成失败：ID生成异常");
            }
            
            if (result.getImageBase64() == null || result.getImageBase64().isEmpty()) {
                log.error("验证码图片Base64为空");
                return Result.error("验证码生成失败：图片生成异常");
            }
            
            Map<String, String> data = new HashMap<>();
            data.put("captchaId", result.getCaptchaId());
            data.put("imageBase64", result.getImageBase64());
            log.info("验证码生成成功 - captchaId: {}, imageBase64长度: {}", 
                    result.getCaptchaId(), result.getImageBase64().length());
            return Result.success(data);
        } catch (Exception e) {
            log.error("生成验证码异常", e);
            // 记录完整的堆栈跟踪
            log.error("异常堆栈: ", e);
            String errorMsg = "验证码生成失败";
            if (e.getMessage() != null) {
                errorMsg += "：" + e.getMessage();
            }
            return Result.error(errorMsg);
        }
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public Result<?> health() {
        return Result.success("auth-service is running");
    }
}
