package com.zhiyiqianmian.auth.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.auth.dto.ConsentUpsertRequest;
import com.zhiyiqianmian.auth.dto.DsarCreateRequest;
import com.zhiyiqianmian.auth.entity.DataSubjectRequest;
import com.zhiyiqianmian.auth.entity.PrivacyConsent;
import com.zhiyiqianmian.auth.mapper.DataSubjectRequestMapper;
import com.zhiyiqianmian.auth.mapper.PrivacyConsentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GDPR/CCPA 隐私合规服务（最小骨架）
 * - consent：仅用于“非服务必要”或“EU/US 持久化”等场景的叠加依据
 * - DSAR：导出/删除/访问/opt-out 请求受理与追踪
 */
@Slf4j
@Service
public class PrivacyService {

    @Autowired
    private PrivacyConsentMapper consentMapper;

    @Autowired
    private DataSubjectRequestMapper dsarMapper;

    @Transactional
    public PrivacyConsent upsertConsent(Long userId, ConsentUpsertRequest req, String ip, String ua) {
        // 简化：按 user + type 找最新一条
        PrivacyConsent existing = consentMapper.selectOne(
                new LambdaQueryWrapper<PrivacyConsent>()
                        .eq(PrivacyConsent::getUserId, userId)
                        .eq(PrivacyConsent::getConsentType, req.getConsentType())
                        .orderByDesc(PrivacyConsent::getGrantedAt)
                        .last("LIMIT 1")
        );

        PrivacyConsent row = new PrivacyConsent();
        row.setUserId(userId);
        row.setConsentType(req.getConsentType());
        row.setConsentVersion(req.getConsentVersion());
        row.setIsGranted(Boolean.TRUE.equals(req.getGranted()) ? 1 : 0);
        row.setGrantedAt(LocalDateTime.now());
        row.setRevokedAt(Boolean.TRUE.equals(req.getGranted()) ? null : LocalDateTime.now());
        row.setSource("api");
        row.setIp(ip);
        row.setUserAgent(ua);
        Map<String, Object> extra = new HashMap<>();
        extra.put("market", req.getMarket());
        row.setExtraJson(JSON.toJSONString(extra));
        consentMapper.insert(row);
        return row;
    }

    @Transactional
    public DataSubjectRequest createDsar(Long userId, DsarCreateRequest req) {
        DataSubjectRequest row = new DataSubjectRequest();
        row.setUserId(userId);
        row.setRequestType(req.getRequestType());
        row.setStatus("pending");
        row.setMarket(req.getMarket());
        row.setReason(req.getReason());
        row.setRequestedAt(LocalDateTime.now());
        row.setExtraJson(JSON.toJSONString(Map.of("legalBasisDefault", "contract")));
        dsarMapper.insert(row);
        return row;
    }

    public List<DataSubjectRequest> listDsar(Long userId) {
        return dsarMapper.selectList(
                new LambdaQueryWrapper<DataSubjectRequest>()
                        .eq(DataSubjectRequest::getUserId, userId)
                        .orderByDesc(DataSubjectRequest::getRequestedAt)
        );
    }
}

