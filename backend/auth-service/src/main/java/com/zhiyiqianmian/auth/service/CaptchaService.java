package com.zhiyiqianmian.auth.service;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 图形验证码服务
 */
@Slf4j
@Service
public class CaptchaService {

    private final DefaultKaptcha kaptcha;

    @Value("${captcha.expire-seconds:300}")
    private int expireSeconds;

    // 本地开发环境：使用内存 Map 存储验证码，避免依赖 Redis
    private final Map<String, CaptchaEntry> store = new ConcurrentHashMap<>();

    public CaptchaService() {
        try {
            this.kaptcha = createKaptcha();
            log.info("验证码服务初始化成功");
        } catch (Exception e) {
            log.error("验证码服务初始化失败", e);
            throw new RuntimeException("验证码服务初始化失败：" + e.getMessage(), e);
        }
    }

    /**
     * 创建Kaptcha实例
     */
    private DefaultKaptcha createKaptcha() {
        try {
            DefaultKaptcha kaptcha = new DefaultKaptcha();
            Properties properties = new Properties();
            // 图片宽度
            properties.setProperty("kaptcha.image.width", "120");
            // 图片高度
            properties.setProperty("kaptcha.image.height", "40");
            // 字符个数
            properties.setProperty("kaptcha.textproducer.char.length", "4");
            // 字符集
            properties.setProperty("kaptcha.textproducer.char.string", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ");
            // 字体大小（减小字体避免字体加载问题）
            properties.setProperty("kaptcha.textproducer.font.size", "28");
            // 字体名称（使用系统默认字体，避免字体加载失败）
            properties.setProperty("kaptcha.textproducer.font.names", "Arial");
            // 字体颜色
            properties.setProperty("kaptcha.textproducer.font.color", "0,0,0");
            // 字符间距
            properties.setProperty("kaptcha.textproducer.char.space", "5");
            // 干扰线颜色
            properties.setProperty("kaptcha.noise.color", "128,128,128");
            // 背景颜色
            properties.setProperty("kaptcha.background.color.from", "245,247,250");
            properties.setProperty("kaptcha.background.color.to", "245,247,250");
            // 边框
            properties.setProperty("kaptcha.border", "yes");
            properties.setProperty("kaptcha.border.color", "200,200,200");
            // 边框厚度
            properties.setProperty("kaptcha.border.thickness", "1");
            
            Config config = new Config(properties);
            kaptcha.setConfig(config);
            
            // 测试生成，确保配置正确
            String testCode = kaptcha.createText();
            if (testCode == null || testCode.isEmpty()) {
                throw new RuntimeException("验证码配置测试失败：无法生成测试验证码");
            }
            log.debug("验证码配置测试成功，测试码: {}", testCode);
            
            return kaptcha;
        } catch (Exception e) {
            log.error("创建Kaptcha实例失败", e);
            throw new RuntimeException("创建验证码生成器失败：" + e.getMessage(), e);
        }
    }

    /**
     * 生成图形验证码
     * 
     * @return 验证码信息（包含captchaId和base64图片）
     * @throws RuntimeException 如果生成失败
     */
    public CaptchaResult generateCaptcha() {
        try {
            // 生成验证码文本
            String code = kaptcha.createText();
            if (code == null || code.isEmpty()) {
                log.error("验证码文本生成失败");
                throw new RuntimeException("验证码生成失败：无法生成验证码文本");
            }
            
            // 生成验证码图片
            BufferedImage image = kaptcha.createImage(code);
            if (image == null) {
                log.error("验证码图片生成失败");
                throw new RuntimeException("验证码生成失败：无法生成验证码图片");
            }
            
            // 生成唯一ID
            String captchaId = UUID.randomUUID().toString().replace("-", "");

            // 存入内存 Map，记录过期时间戳
            long expireAt = System.currentTimeMillis() + expireSeconds * 1000L;
            store.put("captcha:" + captchaId, new CaptchaEntry(code.toLowerCase(), expireAt));
            
            // 将图片转换为Base64
            String base64Image = imageToBase64(image);
            if (base64Image == null || base64Image.isEmpty()) {
                log.error("验证码图片Base64转换失败");
                store.remove("captcha:" + captchaId); // 清理已存储的验证码
                throw new RuntimeException("验证码生成失败：图片转换失败");
            }
            
            log.debug("生成图形验证码成功 - captchaId: {}, code: {}", captchaId, code);
            
            return new CaptchaResult(captchaId, base64Image);
        } catch (Exception e) {
            log.error("生成图形验证码异常", e);
            throw new RuntimeException("验证码生成失败：" + e.getMessage(), e);
        }
    }

    /**
     * 验证图形验证码
     * 
     * @param captchaId 验证码ID
     * @param code 用户输入的验证码
     * @return 是否验证通过
     */
    public boolean verifyCaptcha(String captchaId, String code) {
        if (captchaId == null || code == null) {
            return false;
        }
        
        String key = "captcha:" + captchaId;
        CaptchaEntry entry = store.get(key);

        if (entry == null || entry.expireAt < System.currentTimeMillis()) {
            store.remove(key);
            log.warn("验证码不存在或已过期 - captchaId: {}", captchaId);
            return false;
        }

        boolean valid = entry.code.equalsIgnoreCase(code.trim());
        
        if (valid) {
            // 验证成功后删除验证码（一次性使用）
            store.remove(key);
            log.debug("图形验证码验证成功 - captchaId: {}", captchaId);
        } else {
            log.warn("图形验证码验证失败 - captchaId: {}, 输入: {}, 正确: {}", captchaId, code, entry.code);
        }
        
        return valid;
    }

    /**
     * 将BufferedImage转换为Base64字符串
     */
    private String imageToBase64(BufferedImage image) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            log.error("图片转换Base64失败", e);
            return null;
        }
    }

    /**
     * 验证码结果
     */
    public static class CaptchaResult {
        private String captchaId;
        private String imageBase64;

        public CaptchaResult(String captchaId, String imageBase64) {
            this.captchaId = captchaId;
            this.imageBase64 = imageBase64;
        }

        public String getCaptchaId() {
            return captchaId;
        }

        public String getImageBase64() {
            return imageBase64;
        }
    }

    /**
     * 内存存储结构
     */
    private static class CaptchaEntry {
        final String code;
        final long expireAt;

        CaptchaEntry(String code, long expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }
    }
}
