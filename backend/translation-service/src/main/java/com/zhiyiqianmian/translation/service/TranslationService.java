package com.zhiyiqianmian.translation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhiyiqianmian.translation.dto.TranslationRequest;
import com.zhiyiqianmian.translation.dto.TranslationResponse;
import com.zhiyiqianmian.translation.entity.TranslationRecord;
import com.zhiyiqianmian.translation.mapper.TranslationRecordMapper;
import com.zhiyiqianmian.translation.client.AiServiceClient;
import com.zhiyiqianmian.common.security.EncryptedField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 转译服务 - 核心服务层
 * 业务逻辑处理
 */
@Slf4j
@Service
public class TranslationService {

    @Autowired
    private TranslationRecordMapper translationRecordMapper;

    @Autowired
    private AiServiceClient aiServiceClient;

    @Autowired
    private TranslationEngine translationEngine;

    @Autowired
    private BattlefieldDetector battlefieldDetector;

    /**
     * 单文本转译
     */
    @Transactional
    public TranslationResponse translate(TranslationRequest request) {
        long startTime = System.currentTimeMillis();

        // 创建转译记录
        TranslationRecord record = new TranslationRecord();
        // TODO: 用户体系打通后，从登录上下文中获取真实用户ID
        // 当前 schema 中 translation_record.user_id 为 NOT NULL，
        // 为避免插入失败，这里先使用系统占位用户ID（0L）
        record.setUserId(0L);
        // 加密存储：translation_record.source_text / translated_text（AAD 绑定 brandId + targetLang）
        // 使用 targetLang 作为 AAD 的一部分，因为实体中没有 targetMarket 字段
        String aad = "translation:brandId=" + request.getBrandId() + ",lang=" + 
                (request.getTargetLang() != null ? request.getTargetLang() : "unknown");
        record.setSourceText(EncryptedField.encrypt(request.getSourceText(), aad));
        record.setSourceLang(request.getSourceLang());
        record.setTargetLang(request.getTargetLang());
        record.setBrandId(request.getBrandId());
        record.setStatus(0); // 处理中
        record.setCreateTime(LocalDateTime.now());
        translationRecordMapper.insert(record);

        try {
            // 使用转译引擎进行转译（集成四大战场策略）
            TranslationResponse engineResponse = translationEngine.translate(request);
            String translatedText = engineResponse.getTranslatedText();

            // 更新转译记录（使用相同的 AAD）
            record.setTranslatedText(EncryptedField.encrypt(translatedText, aad));
            record.setStatus(1); // 成功
            record.setUpdateTime(LocalDateTime.now());
            translationRecordMapper.updateById(record);

            // 构建响应
            TranslationResponse response = new TranslationResponse();
            BeanUtils.copyProperties(record, response);
            // 返回明文
            response.setSourceText(request.getSourceText());
            response.setTranslatedText(translatedText);
            response.setTranslateTime(record.getUpdateTime());
            response.setDuration(System.currentTimeMillis() - startTime);

            return response;
        } catch (Exception e) {
            log.error("转译失败", e);
            // 更新为失败状态
            record.setStatus(2); // 失败
            record.setUpdateTime(LocalDateTime.now());
            translationRecordMapper.updateById(record);
            throw new RuntimeException("转译失败: " + e.getMessage());
        }
    }

    /**
     * 批量转译
     */
    public List<TranslationResponse> batchTranslate(List<TranslationRequest> requests) {
        return translationEngine.batchTranslate(requests);
    }

    /**
     * 获取转译历史（分页）
     */
    public Page<TranslationResponse> getHistory(Integer page, Integer size, Long brandId) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        Page<TranslationRecord> recordPage = new Page<>(page, size);
        LambdaQueryWrapper<TranslationRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (brandId != null) {
            wrapper.eq(TranslationRecord::getBrandId, brandId);
        }
        
        wrapper.orderByDesc(TranslationRecord::getCreateTime);
        Page<TranslationRecord> result = translationRecordMapper.selectPage(recordPage, wrapper);
        
        // 转换为响应DTO并解密
        Page<TranslationResponse> responsePage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<TranslationResponse> responses = result.getRecords().stream()
                .map(record -> {
                    TranslationResponse response = new TranslationResponse();
                    BeanUtils.copyProperties(record, response);
                    
                    // 解密返回
                    if (StringUtils.hasText(record.getSourceText()) && record.getBrandId() != null) {
                        try {
                            String aad = "translation:brandId=" + record.getBrandId() + ",lang=" + 
                                    (record.getTargetLang() != null ? record.getTargetLang() : "unknown");
                            response.setSourceText(EncryptedField.decrypt(record.getSourceText(), aad));
                        } catch (Exception e) {
                            log.warn("解密源文本失败: recordId={}", record.getId(), e);
                        }
                    }
                    if (StringUtils.hasText(record.getTranslatedText()) && record.getBrandId() != null) {
                        try {
                            String aad = "translation:brandId=" + record.getBrandId() + ",lang=" + 
                                    (record.getTargetLang() != null ? record.getTargetLang() : "unknown");
                            response.setTranslatedText(EncryptedField.decrypt(record.getTranslatedText(), aad));
                        } catch (Exception e) {
                            log.warn("解密转译文本失败: recordId={}", record.getId(), e);
                        }
                    }
                    
                    response.setTranslateTime(record.getUpdateTime());
                    return response;
                })
                .collect(Collectors.toList());
        
        responsePage.setRecords(responses);
        return responsePage;
    }

    /**
     * 获取转译详情
     */
    public TranslationResponse getDetail(Long id) {
        TranslationRecord record = translationRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("转译记录不存在");
        }
        
        TranslationResponse response = new TranslationResponse();
        BeanUtils.copyProperties(record, response);
        
        // 解密返回
        if (StringUtils.hasText(record.getSourceText()) && record.getBrandId() != null) {
            try {
                String aad = "translation:brandId=" + record.getBrandId() + ",lang=" + 
                        (record.getTargetLang() != null ? record.getTargetLang() : "unknown");
                response.setSourceText(EncryptedField.decrypt(record.getSourceText(), aad));
            } catch (Exception e) {
                log.warn("解密源文本失败: recordId={}", record.getId(), e);
            }
        }
        if (StringUtils.hasText(record.getTranslatedText()) && record.getBrandId() != null) {
            try {
                String aad = "translation:brandId=" + record.getBrandId() + ",lang=" + 
                        (record.getTargetLang() != null ? record.getTargetLang() : "unknown");
                response.setTranslatedText(EncryptedField.decrypt(record.getTranslatedText(), aad));
            } catch (Exception e) {
                log.warn("解密转译文本失败: recordId={}", record.getId(), e);
            }
        }
        
        response.setTranslateTime(record.getUpdateTime());
        return response;
    }

    /**
     * 识别战场类型
     */
    public String detectBattlefield(String category) {
        if (!StringUtils.hasText(category)) {
            return "场景生活型"; // 默认战场
        }
        return battlefieldDetector.detectBattlefield(category);
    }
}
