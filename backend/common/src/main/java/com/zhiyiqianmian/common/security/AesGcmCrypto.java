package com.zhiyiqianmian.common.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES-256-GCM 加密工具（推荐用于合规的加密存储）
 *
 * 约定：
 * - 密钥：32 bytes（AES-256），来自环境变量/配置：APP_AES256_KEY_B64
 * - 输出格式：Base64( IV(12) || CIPHERTEXT+TAG )
 * - AAD：可选（用于绑定租户/用户/字段等上下文，防止剪切粘贴攻击）
 */
public final class AesGcmCrypto {

    private static final int KEY_LEN = 32;
    private static final int IV_LEN = 12; // GCM 推荐 12
    private static final int TAG_BITS = 128;

    private static final SecureRandom RNG = new SecureRandom();

    private AesGcmCrypto() {}

    public static SecretKey keyFromBase64(String keyB64) {
        if (keyB64 == null || keyB64.isBlank()) {
            throw new IllegalStateException("Missing AES key: APP_AES256_KEY_B64");
        }
        byte[] keyBytes = Base64.getDecoder().decode(keyB64);
        if (keyBytes.length != KEY_LEN) {
            throw new IllegalStateException("Invalid AES key length, expected 32 bytes (AES-256)");
        }
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static String encryptToBase64(SecretKey key, String plaintext, String aad) {
        if (plaintext == null) return null;
        try {
            byte[] iv = new byte[IV_LEN];
            RNG.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(TAG_BITS, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            if (aad != null && !aad.isBlank()) {
                cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
            }

            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            ByteBuffer bb = ByteBuffer.allocate(iv.length + ct.length);
            bb.put(iv);
            bb.put(ct);
            return Base64.getEncoder().encodeToString(bb.array());
        } catch (Exception e) {
            throw new RuntimeException("AES-GCM encrypt failed", e);
        }
    }

    public static String decryptFromBase64(SecretKey key, String ciphertextB64, String aad) {
        if (ciphertextB64 == null) return null;
        try {
            byte[] all = Base64.getDecoder().decode(ciphertextB64);
            if (all.length < IV_LEN + 1) {
                throw new IllegalArgumentException("Invalid ciphertext");
            }
            byte[] iv = new byte[IV_LEN];
            byte[] ct = new byte[all.length - IV_LEN];
            System.arraycopy(all, 0, iv, 0, IV_LEN);
            System.arraycopy(all, IV_LEN, ct, 0, ct.length);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(TAG_BITS, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            if (aad != null && !aad.isBlank()) {
                cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
            }
            byte[] pt = cipher.doFinal(ct);
            return new String(pt, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("AES-GCM decrypt failed", e);
        }
    }
}

