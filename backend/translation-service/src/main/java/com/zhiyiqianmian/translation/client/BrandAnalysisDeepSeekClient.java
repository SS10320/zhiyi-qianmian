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
 * 品牌分析专用的 DeepSeek API 客户端
 * 使用独立的 API Key，避免与翻译服务混淆
 */
@Slf4j
@Component
public class BrandAnalysisDeepSeekClient {

    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";

    @Value("${brand-analysis.deepseek.api-key:}")
    private String apiKey;

    @Value("${brand-analysis.deepseek.model:deepseek-chat}")
    private String model;

    @Value("${brand-analysis.deepseek.temperature:0.7}")
    private double temperature;

    @Value("${brand-analysis.deepseek.max-tokens:4000}")
    private int maxTokens;

    @Value("${brand-analysis.deepseek.reasoning-effort:medium}")
    private String reasoningEffort;

    private final RestTemplate restTemplate;

    public BrandAnalysisDeepSeekClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 调用 DeepSeek API 进行品牌分析
     *
     * @param prompt 分析提示词
     * @return AI 响应文本
     */
    public String analyze(String prompt) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("品牌分析 DeepSeek API Key 未配置，请在 application.yml 中配置 brand-analysis.deepseek.api-key");
        }

        try {
            // 构建请求消息
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 系统提示词
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "你是一位专业的跨境电商品牌策略分析专家，擅长根据品牌和产品信息判断最适合的内容生成策略。");
            messages.add(systemMessage);
            
            // 用户消息（分析提示词）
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
            if (model != null && (model.contains("reasoner") || model.contains("v3.2"))) {
                requestBody.put("reasoning_effort", reasoningEffort);
                log.info("品牌分析启用深度思考模式: model={}, reasoning_effort={}", model, reasoningEffort);
            }

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String requestBodyJson = JSON.toJSONString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(requestBodyJson, headers);

            log.info("调用品牌分析 DeepSeek API: model={}", model);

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
                    String content = message.getString("content");
                    
                    log.info("品牌分析 DeepSeek API 调用成功: length={}", content.length());
                    return content.trim();
                } else {
                    throw new RuntimeException("品牌分析 DeepSeek API 返回格式错误: " + response.getBody());
                }
            } else {
                throw new RuntimeException("品牌分析 DeepSeek API 请求失败: " + response.getStatusCode());
            }

        } catch (Exception e) {
            log.error("品牌分析 DeepSeek API 调用失败", e);
            throw new RuntimeException("品牌分析失败: " + e.getMessage(), e);
        }
    }
}
