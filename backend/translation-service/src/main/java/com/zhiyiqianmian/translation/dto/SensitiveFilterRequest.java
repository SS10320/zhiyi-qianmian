package com.zhiyiqianmian.translation.dto;

import lombok.Data;

@Data
public class SensitiveFilterRequest {
    private String text;
    /**
     * 是否输出脱敏后的文本
     */
    private Boolean returnMaskedText;
    /**
     * 是否同时做合规敏感词（Trie）匹配（需要 market/category 才能加载规则）
     */
    private Boolean includeComplianceSensitiveWords;
    private String market;
    private String category;
}

