package com.zhiyiqianmian.translation.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * AI服务客户端 - 核心服务层调用AI引擎层
 * 使用 DeepSeek API 进行转译
 */
@Service
public class AiServiceClient {

    @Autowired
    private DeepSeekClient deepSeekClient;

    /**
     * 调用AI服务进行转译
     *
     * @param prompt 转译提示词（包含原始文本和转译要求）
     * @param sourceLang 源语言
     * @param targetLang 目标语言
     * @param brandStyle 品牌风格（可选）
     * @param context 上下文信息（可选）
     * @return 转译后的文本
     */
    public String translate(String prompt, String sourceLang, String targetLang, 
                            String brandStyle, String context) {
        return deepSeekClient.translate(prompt, sourceLang, targetLang, brandStyle, context);
    }
}
