package com.zhiyiqianmian.translation.client;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * DeepSeek API 客户端
 * 直接调用 DeepSeek API 进行文本转译
 */
@Slf4j
@Component
public class DeepSeekClient {

    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";

    @Value("${deepseek.api-key:}")
    private String apiKey;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    @Value("${deepseek.temperature:0.7}")
    private double temperature;

    @Value("${deepseek.max-tokens:4000}")
    private int maxTokens;

    @Value("${deepseek.reasoning-effort:medium}")
    private String reasoningEffort;

    private final RestTemplate restTemplate;

    public DeepSeekClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 调用 DeepSeek API 进行转译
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
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("DeepSeek API Key 未配置，请在 application.yml 中配置 deepseek.api-key");
        }

        try {
            // 构建请求消息
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 系统提示词
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", buildSystemPrompt(sourceLang, targetLang, brandStyle, context));
            messages.add(systemMessage);
            
            // 用户消息（转译提示词）
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", messages);
            requestBody.put("temperature", temperature);
            requestBody.put("max_tokens", maxTokens);
            requestBody.put("stream", false);
            
            // DeepSeek V3.2 深度思考模式配置
            // 如果使用 deepseek-reasoner 模型，添加 reasoning_effort 参数
            if (model != null && (model.contains("reasoner") || model.contains("v3.2"))) {
                requestBody.put("reasoning_effort", reasoningEffort);
                log.info("启用深度思考模式: model={}, reasoning_effort={}", model, reasoningEffort);
            }

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (apiKey != null && !apiKey.isEmpty()) {
                headers.setBearerAuth(apiKey);
            }

            String requestBodyJson = JSON.toJSONString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(requestBodyJson, headers);

            log.info("调用 DeepSeek API: model={}, sourceLang={}, targetLang={}", 
                    model, sourceLang, targetLang);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    DEEPSEEK_API_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject responseJson = JSON.parseObject(response.getBody());
                
                // 解析响应
                if (responseJson.containsKey("choices") && responseJson.getJSONArray("choices").size() > 0) {
                    JSONObject choice = responseJson.getJSONArray("choices").getJSONObject(0);
                    JSONObject message = choice.getJSONObject("message");
                    String translatedText = message.getString("content");
                    
                    log.info("DeepSeek API 转译成功: length={}", translatedText.length());
                    return translatedText.trim();
                } else {
                    throw new RuntimeException("DeepSeek API 返回格式错误: " + response.getBody());
                }
            } else {
                throw new RuntimeException("DeepSeek API 请求失败: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("DeepSeek API 调用失败", e);
            throw new RuntimeException("转译失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建系统提示词（针对深度思考模式优化）
     */
    private String buildSystemPrompt(String sourceLang, String targetLang, 
                                     String brandStyle, String context) {
        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一位专业的跨境电商本地化与营销文案专家，擅长为 Amazon US 生成高转化率的产品详情页文案。\n\n");
        systemPrompt.append("7. 严格遵守合规要求：禁止虚构功效、禁止医疗/金融等高风险违规承诺，避免敏感或歧视性用语\n\n");
        systemPrompt.append("现在请你按以下【固定输出格式】给出结果（英文）：\n");
        systemPrompt.append("TITLE: <一行英文标题>\n");
        systemPrompt.append("BULLETS:\n");
        systemPrompt.append("- <要点1>\n");
        systemPrompt.append("- <要点2>\n");
        systemPrompt.append("- <要点3>\n");
        systemPrompt.append("- <要点4>\n");
        systemPrompt.append("- <要点5>\n");
        systemPrompt.append("DESCRIPTION:\n");
        systemPrompt.append("<一段或多段英文产品描述>\n");
        if (brandStyle != null && !brandStyle.isEmpty()) {
            systemPrompt.append("品牌风格：").append(brandStyle).append("\n");
        }
        
        if (context != null && !context.isEmpty()) {
            systemPrompt.append("上下文：").append(context).append("\n");
        }
        
        systemPrompt.append("\n请开始深度思考并转译：");
        
        return systemPrompt.toString();
    }
}
