package com.zhiyiqianmian.translation.service;

import com.zhiyiqianmian.translation.client.AiServiceClient;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.dto.TranslationResponse;
import com.zhiyiqianmian.translation.strategy.BattlefieldStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 转译引擎核心服务 - 核心服务层
 * 集成四大战场转译策略，实现智能文化转译
 */
@Slf4j
@Service
public class TranslationEngine {

    @Autowired
    private BattlefieldDetector battlefieldDetector;

    @Autowired
    private List<BattlefieldStrategy> battlefieldStrategies;

    @Autowired
    private AiServiceClient aiServiceClient;

    @Autowired
    private CrossBorderPolicyService crossBorderPolicyService;

    private Map<String, BattlefieldStrategy> strategyMap = new HashMap<>();

    /**
     * 初始化策略映射
     */
    @Autowired
    public void initStrategyMap() {
        for (BattlefieldStrategy strategy : battlefieldStrategies) {
            strategyMap.put(strategy.getBattlefieldType(), strategy);
        }
    }

    /**
     * 单条转译
     */
    public TranslationResponse translate(TranslationRequest request) {
        long startTime = System.currentTimeMillis();

        // 1. 识别战场类型
        String battlefield = request.getBattlefield();
        if (!StringUtils.hasText(battlefield)) {
            battlefield = battlefieldDetector.detectBattlefield(request.getCategory());
            request.setBattlefield(battlefield);
        }

        // 2. 获取战场策略
        BattlefieldStrategy strategy = strategyMap.get(battlefield);
        if (strategy == null) {
            log.warn("未找到战场策略，使用默认: battlefield={}", battlefield);
            strategy = strategyMap.get("场景生活型");
        }

        // 3. 预处理：应用语义库替换
        String processedText = strategy.preprocess(request, request.getSourceText());
        log.debug("预处理完成: original={}, processed={}", request.getSourceText(), processedText);

        // 4. 构建转译提示词
        String prompt = strategy.buildPrompt(request, processedText);

        // 4.5 跨境同步合规审计（CN -> 目标区域节点缓存；默认法律依据 contract）
        // 规则来自你的确认：EU/US 仅缓存非持久化；仅允许 profile/copywriting/analytics 跨境；log 禁止持久化
        String targetRegion = normalizeTargetRegion(request.getTargetMarket(), request.getTargetLang());
        crossBorderPolicyService.recordOrBlock(
                null,
                request.getBrandId(),
                CrossBorderPolicyService.DataType.copywriting,
                targetRegion,
                buildPurpose(request),
                "masked",
                "contract",
                false,
                request.getSourceText()
        );

        // 5. 调用AI引擎生成（使用 DeepSeek API）
        String translatedText;
        try {
            translatedText = aiServiceClient.translate(
                    prompt,
                    request.getSourceLang(),
                    request.getTargetLang(),
                    request.getBrandStyle(),
                    request.getContext()
            );
        } catch (Exception e) {
            log.error("AI转译失败", e);
            throw new RuntimeException("转译失败: " + e.getMessage());
        }

        // 6. 后处理：优化转译结果
        translatedText = strategy.postprocess(request, translatedText);

        // 7. 构建响应
        TranslationResponse response = new TranslationResponse();
        response.setSourceText(request.getSourceText());
        response.setTranslatedText(translatedText);
        response.setSourceLang(request.getSourceLang());
        response.setTargetLang(request.getTargetLang());
        response.setStatus(1); // 成功
        response.setDuration(System.currentTimeMillis() - startTime);

        log.info("转译完成: battlefield={}, duration={}ms", battlefield, response.getDuration());
        return response;
    }

    private String buildPurpose(TranslationRequest request) {
        String market = request.getTargetMarket() != null ? request.getTargetMarket() : "UNKNOWN";
        return market + "市场文案本地化适配";
    }

    /**
     * 将目标市场/语言粗映射到区域（用于跨境审计）
     * - 主区域 CN
     * - 其他按市场简化映射（后续可用元数据表驱动）
     */
    private String normalizeTargetRegion(String targetMarket, String targetLang) {
        if (targetMarket == null) {
            if ("ja".equalsIgnoreCase(targetLang)) return "JP";
            if ("en".equalsIgnoreCase(targetLang)) return "US";
            return "UNKNOWN";
        }
        String m = targetMarket.trim();
        if (m.contains("日本") || m.equalsIgnoreCase("JP") || m.equalsIgnoreCase("Japan")) return "JP";
        if (m.contains("美国") || m.equalsIgnoreCase("US") || m.equalsIgnoreCase("United States")) return "US";
        if (m.contains("欧") || m.equalsIgnoreCase("EU") || m.equalsIgnoreCase("Europe")) return "EU";
        if (m.contains("东南亚") || m.equalsIgnoreCase("SEA")) return "SEA";
        return m.toUpperCase();
    }

    /**
     * 批量转译
     */
    public List<TranslationResponse> batchTranslate(List<TranslationRequest> requests) {
        return requests.stream()
                .map(this::translate)
                .collect(java.util.stream.Collectors.toList());
    }
}
