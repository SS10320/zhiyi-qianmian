package com.zhiyiqianmian.common.security;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;

/**
 * 密钥提供器（统一管理 AES-256 Key 的加载来源）
 */
@Slf4j
public final class CryptoKeyProvider {

    private static volatile SecretKey cachedKey;

    /**
     * 本地开发兜底密钥（仅用于开发/联调环境，避免因为环境变量缺失导致服务直接 500）
     *
     * 注意：
     * - 线上环境必须通过系统环境变量 APP_AES256_KEY_B64 显式配置，禁止依赖此默认值
     * - 如需更换，请同步清理或迁移已有加密数据
     */
    private static final String DEV_FALLBACK_KEY_B64 = "MDEyMzQ1Njc4OUFCQ0RFRjAxMjM0NTY3ODlBQkNERUY="; // "0123456789ABCDEF0123456789ABCDEF"

    private CryptoKeyProvider() {}

    public static SecretKey getAesKey() {
        if (cachedKey != null) return cachedKey;
        synchronized (CryptoKeyProvider.class) {
            if (cachedKey == null) {
                String keyB64 = System.getenv("APP_AES256_KEY_B64");
                if (keyB64 == null || keyB64.isBlank()) {
                    log.warn("APP_AES256_KEY_B64 未配置，使用开发环境默认 AES 密钥（仅用于本地调试）");
                    keyB64 = DEV_FALLBACK_KEY_B64;
                }
                cachedKey = AesGcmCrypto.keyFromBase64(keyB64);
            }
            return cachedKey;
        }
    }
}

