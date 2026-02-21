package com.zhiyiqianmian.auth.service;

import com.zhiyiqianmian.auth.dto.LoginRequest;
import com.zhiyiqianmian.auth.dto.LoginResponse;
import com.zhiyiqianmian.auth.dto.RegisterRequest;
import com.zhiyiqianmian.auth.entity.User;
import com.zhiyiqianmian.auth.exception.BusinessException;
import com.zhiyiqianmian.auth.mapper.UserMapper;
import com.zhiyiqianmian.auth.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 认证服务 - 核心服务层
 */
@Slf4j
@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CaptchaService captchaService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 手机号正则：11位数字，1开头
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 用户登录（仅密码）
     */
    public LoginResponse login(LoginRequest request) {
        String phone = request.getPhone();
        String password = request.getPassword();
        String captchaId = request.getCaptchaId();
        String captchaCode = request.getCaptchaCode();

        // 验证手机号格式
        if (!isValidPhone(phone)) {
            throw new RuntimeException("手机号格式不正确");
        }

        // 图形验证码（防刷，可选）
        if (captchaId != null && captchaCode != null) {
            if (!captchaService.verifyCaptcha(captchaId, captchaCode)) {
                throw new RuntimeException("图形验证码错误");
            }
        }

        // 查询用户
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new RuntimeException("手机号未注册，请先注册");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系客服");
        }

        if (password == null || password.isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        boolean loginSuccess = passwordEncoder.matches(password, user.getPassword());
        if (!loginSuccess) {
            throw new RuntimeException("密码错误");
        }

        // 生成JWT令牌
        String token = jwtUtil.generateToken(user.getId(), user.getPhone());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setPhone(user.getPhone());
        response.setUsername(user.getUsername());
        response.setExpiration(86400000L); // 24小时

        log.info("用户登录成功: userId={}, phone={}", user.getId(), phone);
        return response;
    }

    /**
     * 用户注册
     */
    @Transactional
    public void register(RegisterRequest request) {
        String phone = request.getPhone();
        String password = request.getPassword();
        Boolean agreedTerms = request.getAgreedTerms();
        Boolean agreedPrivacy = request.getAgreedPrivacy();

        // 验证必填字段（使用业务异常，返回 400）
        if (phone == null || phone.isEmpty()) {
            throw new BusinessException("手机号不能为空", 400);
        }
        if (!isValidPhone(phone)) {
            throw new BusinessException("手机号格式不正确", 400);
        }
        if (password == null || password.isEmpty()) {
            throw new BusinessException("密码不能为空", 400);
        }
        if (password.length() < 6) {
            throw new BusinessException("密码长度不能少于6位", 400);
        }
        if (agreedTerms == null || !agreedTerms) {
            throw new BusinessException("请同意用户协议", 400);
        }
        if (agreedPrivacy == null || !agreedPrivacy) {
            throw new BusinessException("请同意隐私政策", 400);
        }

        // 检查手机号是否已注册
        int count = userMapper.existsByPhone(phone);
        if (count > 0) {
            throw new BusinessException("手机号已被注册", 409);
        }

        // 创建用户
        User user = new User();
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(password)); // BCrypt加密
        // 用户名和邮箱可以为空，但如果是空字符串则设为 null（避免 UNIQUE 约束冲突）
        String username = request.getUsername();
        user.setUsername(username != null && !username.trim().isEmpty() ? username.trim() : null);
        String email = request.getEmail();
        user.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : null);
        user.setStatus(1); // 启用
        user.setAgreedTerms(agreedTerms ? 1 : 0);
        user.setAgreedPrivacy(agreedPrivacy ? 1 : 0);
        user.setAgreedTime(LocalDateTime.now());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        try {
            userMapper.insert(user);
            log.info("用户注册成功: phone={}, userId={}", phone, user.getId());
        } catch (DataIntegrityViolationException e) {
            // 处理数据库约束异常（唯一键冲突）
            String errorMsg = e.getMessage();
            if (errorMsg != null) {
                if (errorMsg.contains("uk_phone") || errorMsg.contains("phone")) {
                    throw new BusinessException("手机号已被注册", 409);
                } else if (errorMsg.contains("uk_username") || errorMsg.contains("username")) {
                    throw new BusinessException("用户名已被使用", 409);
                } else if (errorMsg.contains("uk_email") || errorMsg.contains("email")) {
                    throw new BusinessException("邮箱已被注册", 409);
                }
            }
            log.error("用户注册失败（数据库约束）: phone={}, error={}", phone, e.getMessage());
            throw new BusinessException("注册失败: 数据冲突", 409);
        } catch (Exception e) {
            log.error("用户注册失败: phone={}, error={}", phone, e.getMessage(), e);
            throw new RuntimeException("注册失败: " + e.getMessage(), e);
        }

        log.info("用户注册成功: userId={}, phone={}", user.getId(), phone);
    }

    /**
     * 修改密码（无短信能力下：使用旧密码 + 图形验证码）
     */
    @Transactional
    public void resetPassword(String phone, String oldPassword, String newPassword, String captchaId, String captchaCode) {
        // 验证必填字段
        if (phone == null || phone.isEmpty()) {
            throw new RuntimeException("手机号不能为空");
        }
        if (!isValidPhone(phone)) {
            throw new RuntimeException("手机号格式不正确");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            throw new RuntimeException("新密码不能为空");
        }
        if (newPassword.length() < 6) {
            throw new RuntimeException("密码长度不能少于6位");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new RuntimeException("旧密码不能为空");
        }
        if (captchaId == null || captchaId.isEmpty() || captchaCode == null || captchaCode.isEmpty()) {
            throw new RuntimeException("请完成图形验证码验证");
        }

        // 查询用户
        User user = userMapper.selectByPhone(phone);
        if (user == null) {
            throw new RuntimeException("手机号未注册");
        }

        // 校验旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }

        // 验证图形验证码
        if (!captchaService.verifyCaptcha(captchaId, captchaCode)) {
            throw new RuntimeException("图形验证码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword)); // BCrypt加密
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("密码修改成功: userId={}, phone={}", user.getId(), phone);
    }

    /**
     * 验证Token
     */
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }
}
