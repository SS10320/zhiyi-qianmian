package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 转译响应DTO
 */
@Data
public class TranslationResponse {
    /**
     * 转译记录ID
     */
    private Long id;

    /**
     * 原始文本
     */
    private String sourceText;

    /**
     * 转译文本
     */
    private String translatedText;

    /**
     * 源语言
     */
    private String sourceLang;

    /**
     * 目标语言
     */
    private String targetLang;

    /**
     * 转译状态：0-处理中，1-成功，2-失败
     */
    private Integer status;

    /**
     * 转译时间
     */
    private LocalDateTime translateTime;

    /**
     * 耗时（毫秒）
     */
    private Long duration;
}
