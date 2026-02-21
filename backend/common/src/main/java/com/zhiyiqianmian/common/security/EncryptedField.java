package com.zhiyiqianmian.common.security;

/**
 * 简单的加密字段包装（便于在服务层明确表达哪些字段需要加密存储）
 */
public final class EncryptedField {

    private EncryptedField() {}

    public static String encrypt(String plaintext, String aad) {
        return AesGcmCrypto.encryptToBase64(CryptoKeyProvider.getAesKey(), plaintext, aad);
    }

    public static String decrypt(String ciphertextB64, String aad) {
        return AesGcmCrypto.decryptFromBase64(CryptoKeyProvider.getAesKey(), ciphertextB64, aad);
    }
}

