package com.zhiyiqianmian.translation.service;

import com.alibaba.fastjson2.JSON;
import com.zhiyiqianmian.translation.dto.BrandAnalysisRequest;
import com.zhiyiqianmian.translation.dto.BrandAnalysisResponse;
import com.zhiyiqianmian.translation.entity.BrandRegistration;
import com.zhiyiqianmian.translation.mapper.BrandRegistrationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 品牌分析服务
 * 使用 DeepSeek 进行品牌分析和战场判断
 */
@Slf4j
@Service
public class BrandAnalysisService {

    @Autowired
    private com.zhiyiqianmian.translation.client.BrandAnalysisDeepSeekClient brandAnalysisDeepSeekClient;

    @Autowired
    private BrandRegistrationMapper brandRegistrationMapper;

    /**
     * 分析品牌信息并判断战场类型，并保存到数据库
     */
    @Transactional(rollbackFor = Exception.class)
    public BrandAnalysisResponse analyzeBrand(BrandAnalysisRequest request, Long userId) {
        log.info("开始分析品牌: userId={}, storeName={}, skuName={}", userId, request.getStoreName(), request.getSkuName());

        try {
            // 构建分析提示词
            String prompt = buildAnalysisPrompt(request);
            log.debug("分析提示词构建完成，长度: {}", prompt.length());

            // 调用品牌分析专用的 DeepSeek 客户端进行分析
            String aiResponse = null;
            try {
                aiResponse = brandAnalysisDeepSeekClient.analyze(prompt);
                log.info("DeepSeek API 调用成功，响应长度: {}", aiResponse != null ? aiResponse.length() : 0);
            } catch (Exception e) {
                log.error("DeepSeek API 调用失败，使用备用方案", e);
                // 如果 DeepSeek 调用失败，使用基于关键词的备用方案
                BrandAnalysisResponse fallbackResponse = fallbackAnalysis(request);
                BrandRegistration registration = saveBrandRegistration(request, fallbackResponse, userId);
                fallbackResponse.setBrandId(registration.getId());
                return fallbackResponse;
            }

            // 解析 AI 响应
            BrandAnalysisResponse response = parseAIResponse(aiResponse, request);
            log.info("AI 响应解析完成: battlefield={}, confidence={}", response.getBattlefield(), response.getConfidence());

            // 保存品牌登记信息到数据库
            BrandRegistration registration = saveBrandRegistration(request, response, userId);
            response.setBrandId(registration.getId());

            log.info("品牌分析完成: registrationId={}, battlefield={}, confidence={}", 
                    registration.getId(), response.getBattlefield(), response.getConfidence());

            return response;
        } catch (Exception e) {
            log.error("品牌分析过程中发生错误", e);
            throw e;
        }
    }

    /**
     * 保存品牌登记信息到数据库
     */
    private BrandRegistration saveBrandRegistration(BrandAnalysisRequest request, BrandAnalysisResponse response, Long userId) {
        try {
            BrandRegistration registration = new BrandRegistration();
            
            // 基本信息
            registration.setUserId(userId);
            registration.setTargetMarket(request.getTargetMarket());
            registration.setStoreName(request.getStoreName());
            registration.setBrandName(request.getBrandName());
            registration.setMainCategory(request.getMainCategory());
            registration.setSkuName(request.getSkuName());
            registration.setMaterials(request.getMaterials());
            registration.setOperationGoal(request.getOperationGoal());
            
            // JSON字段转换
            if (request.getPlatforms() != null) {
                registration.setPlatforms(JSON.toJSONString(request.getPlatforms()));
            } else {
                registration.setPlatforms("[]");
            }
            
            if (request.getSellingPoints() != null && !request.getSellingPoints().isEmpty()) {
                registration.setSellingPoints(JSON.toJSONString(request.getSellingPoints()));
            } else {
                registration.setSellingPoints("[]");
            }
            
            if (request.getAmazon() != null) {
                registration.setAmazonInfo(JSON.toJSONString(request.getAmazon()));
            }
            if (request.getTiktok() != null) {
                registration.setTiktokInfo(JSON.toJSONString(request.getTiktok()));
            }
            
            // AI分析结果
            registration.setBattlefield(response.getBattlefield());
            registration.setBattlefieldLabel(response.getBattlefieldLabel());
            registration.setConfidence(response.getConfidence());
            registration.setReasoning(response.getReasoning());
            registration.setComplianceTips(response.getComplianceTips());
            if (response.getStrategies() != null) {
                registration.setStrategies(JSON.toJSONString(response.getStrategies()));
            }
            
            // 状态：1-已提交（等待确认）
            registration.setStatus(1);
            
            log.info("准备保存品牌登记信息到数据库: userId={}, storeName={}", userId, request.getStoreName());
            
            // 保存到数据库
            brandRegistrationMapper.insert(registration);
            
            log.info("品牌登记信息已保存: id={}, userId={}", registration.getId(), userId);
            
            return registration;
        } catch (Exception e) {
            log.error("保存品牌登记信息失败: userId={}, storeName={}", userId, request.getStoreName(), e);
            throw new RuntimeException("保存品牌登记信息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 构建分析提示词
     */
    private String buildAnalysisPrompt(BrandAnalysisRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的跨境电商品牌策略分析专家。请根据以下品牌和产品信息，判断该品牌应该使用哪种战场策略进行内容生成。\n\n");
        
        prompt.append("【品牌信息】\n");
        prompt.append("店铺名称：").append(request.getStoreName()).append("\n");
        if (request.getBrandName() != null && !request.getBrandName().isEmpty()) {
            prompt.append("品牌名称：").append(request.getBrandName()).append("\n");
        }
        prompt.append("主营类目：").append(request.getMainCategory()).append("\n");
        prompt.append("目标市场：").append(request.getTargetMarket()).append("\n");
        prompt.append("电商平台：").append(String.join("、", request.getPlatforms())).append("\n");
        prompt.append("运营目标：").append(request.getOperationGoal()).append("\n\n");

        prompt.append("【产品信息】\n");
        prompt.append("代表性SKU：").append(request.getSkuName()).append("\n");
        prompt.append("核心卖点：\n");
        for (String point : request.getSellingPoints()) {
            prompt.append("- ").append(point).append("\n");
        }
        if (request.getMaterials() != null && !request.getMaterials().isEmpty()) {
            prompt.append("材质/参数/认证：").append(request.getMaterials()).append("\n");
        }
        prompt.append("\n");

        prompt.append("【四大战场类型】\n");
        prompt.append("1. 高感知身份表达型 (identity_expressive)\n");
        prompt.append("   - 适用：服装、配饰、美妆、时尚用品\n");
        prompt.append("   - 特点：强调身份符号、亚文化共鸣、情感表达\n");
        prompt.append("   - 关键词：气质、风格、设计感、个性、时尚、潮流、审美、文化表达\n\n");

        prompt.append("2. 场景生活型 (lifestyle_scene)\n");
        prompt.append("   - 适用：家居、日用、母婴、宠物、户外休闲\n");
        prompt.append("   - 特点：生活场景融合、情感共鸣、温馨体验\n");
        prompt.append("   - 关键词：家居、生活、场景、日常、舒适、温馨、放松\n\n");

        prompt.append("3. 功能增值体验型 (functional_value)\n");
        prompt.append("   - 适用：3C、小家电、工具、运动健身\n");
        prompt.append("   - 特点：功能性强、技术参数、用户体验、便利性\n");
        prompt.append("   - 关键词：功能、性能、技术、实用、便利、高效\n\n");

        prompt.append("4. 专业功能信任型 (professional_trust)\n");
        prompt.append("   - 适用：医疗、安防、工业、汽车\n");
        prompt.append("   - 特点：专业权威、标准认证、安全可靠\n");
        prompt.append("   - 关键词：认证、标准、专业、医疗、工业、安全、可靠\n\n");

        prompt.append("【分析要求】\n");
        prompt.append("请根据以上信息，判断该品牌最适合的战场类型，并返回以下格式的JSON（只返回JSON，不要其他文字）：\n");
        prompt.append("{\n");
        prompt.append("  \"battlefield\": \"战场代码（identity_expressive/lifestyle_scene/functional_value/professional_trust）\",\n");
        prompt.append("  \"battlefieldLabel\": \"战场中文名称\",\n");
        prompt.append("  \"confidence\": 0.85,\n");
        prompt.append("  \"reasoning\": \"判定依据（用户可读的解释，说明为什么是这个战场类型）\",\n");
        prompt.append("  \"strategies\": [\"策略1\", \"策略2\"],\n");
        prompt.append("  \"complianceTips\": \"合规提示（如果有需要特别注意的合规问题）\"\n");
        prompt.append("}\n\n");

        prompt.append("请开始分析：");

        return prompt.toString();
    }

    /**
     * 解析 AI 响应
     */
    private BrandAnalysisResponse parseAIResponse(String aiResponse, BrandAnalysisRequest request) {
        BrandAnalysisResponse response = new BrandAnalysisResponse();

        try {
            // 尝试从响应中提取 JSON
            String jsonStr = extractJsonFromResponse(aiResponse);
            
            // 解析 JSON
            com.alibaba.fastjson2.JSONObject json = com.alibaba.fastjson2.JSON.parseObject(jsonStr);
            
            response.setBattlefield(json.getString("battlefield"));
            response.setBattlefieldLabel(json.getString("battlefieldLabel"));
            response.setConfidence(json.getDouble("confidence"));
            response.setReasoning(json.getString("reasoning"));
            
            // 解析策略列表
            if (json.containsKey("strategies")) {
                List<String> strategies = json.getList("strategies", String.class);
                response.setStrategies(strategies);
            } else {
                // 如果没有策略，使用默认策略
                response.setStrategies(getDefaultStrategies(json.getString("battlefield")));
            }
            
            response.setComplianceTips(json.getString("complianceTips"));

        } catch (Exception e) {
            log.warn("解析 AI 响应失败，使用默认值: {}", e.getMessage());
            // 如果解析失败，使用基于关键词的简单判断
            response = fallbackAnalysis(request);
        }

        return response;
    }

    /**
     * 从响应中提取 JSON
     */
    private String extractJsonFromResponse(String response) {
        // 尝试找到 JSON 对象
        int startIdx = response.indexOf("{");
        int endIdx = response.lastIndexOf("}");
        
        if (startIdx >= 0 && endIdx > startIdx) {
            return response.substring(startIdx, endIdx + 1);
        }
        
        return response;
    }

    /**
     * 基于关键词的简单判断（备用方案）
     */
    private BrandAnalysisResponse fallbackAnalysis(BrandAnalysisRequest request) {
        BrandAnalysisResponse response = new BrandAnalysisResponse();
        
        String skuName = request.getSkuName().toLowerCase();
        String sellingPoints = String.join(" ", request.getSellingPoints()).toLowerCase();
        String materials = request.getMaterials() != null ? request.getMaterials().toLowerCase() : "";
        String allText = skuName + " " + sellingPoints + " " + materials;

        // 简单关键词匹配
        if (allText.contains("医疗") || allText.contains("认证") || allText.contains("fda") || 
            allText.contains("ce") || allText.contains("iso") || allText.contains("工业") || 
            allText.contains("安防") || allText.contains("汽车")) {
            response.setBattlefield("professional_trust");
            response.setBattlefieldLabel("专业功能信任型");
            response.setConfidence(0.75);
            response.setReasoning("检测到专业认证、医疗、工业等关键词，判断为专业功能信任型");
        } else if (allText.contains("裙") || allText.contains("鞋") || allText.contains("包") || 
                   allText.contains("妆") || allText.contains("口红") || allText.contains("时尚") || 
                   allText.contains("气质") || allText.contains("风格") || allText.contains("审美")) {
            response.setBattlefield("identity_expressive");
            response.setBattlefieldLabel("高感知身份表达型");
            response.setConfidence(0.85);
            response.setReasoning("检测到服装、配饰、美妆、时尚等关键词，判断为高感知身份表达型");
        } else if (allText.contains("家居") || allText.contains("婴儿") || allText.contains("儿童") || 
                   allText.contains("宠物") || allText.contains("户外") || allText.contains("露营")) {
            response.setBattlefield("lifestyle_scene");
            response.setBattlefieldLabel("场景生活型");
            response.setConfidence(0.80);
            response.setReasoning("检测到家居、母婴、宠物、户外等关键词，判断为场景生活型");
        } else {
            response.setBattlefield("functional_value");
            response.setBattlefieldLabel("功能增值体验型");
            response.setConfidence(0.70);
            response.setReasoning("基于产品信息，判断为功能增值体验型");
        }

        response.setStrategies(getDefaultStrategies(response.getBattlefield()));
        response.setComplianceTips(null);

        return response;
    }

    /**
     * 获取默认策略
     */
    private List<String> getDefaultStrategies(String battlefield) {
        switch (battlefield) {
            case "identity_expressive":
                return Arrays.asList(
                    "避免将抽象词（如气质、显瘦）直译为抽象词，转为更具体的英文表达",
                    "文案会更强调风格叙事 + 场景氛围 + 文化尊重，减少参数堆砌"
                );
            case "lifestyle_scene":
                return Arrays.asList(
                    "将产品功能与目标市场的典型生活场景深度融合",
                    "功能表达具象化，转化为用户可感知的生活体验"
                );
            case "functional_value":
                return Arrays.asList(
                    "强调功能性和实用性，突出技术参数和性能优势",
                    "注重用户体验和便利性"
                );
            case "professional_trust":
                return Arrays.asList(
                    "专业术语精准转译，确保零失真",
                    "将认证、标准、参数转化为提升信任感的卖点表达"
                );
            default:
                return new ArrayList<>();
        }
    }
}
