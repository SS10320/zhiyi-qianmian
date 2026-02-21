package com.zhiyiqianmian.translation.strategy;

import com.zhiyiqianmian.translation.dto.TranslationRequest;

/**
 * 战场转译策略接口
 * 定义四大战场的转译策略
 */
public interface BattlefieldStrategy {

    /**
     * 获取战场类型
     */
    String getBattlefieldType();

    /**
     * 预处理：应用语义库替换
     */
    String preprocess(TranslationRequest request, String text);

    /**
     * 后处理：优化转译结果
     */
    String postprocess(TranslationRequest request, String translatedText);

    /**
     * 构建转译提示词
     */
    String buildPrompt(TranslationRequest request, String text);
}
