package com.zhiyiqianmian.translation.service;

import com.alibaba.fastjson2.JSON;
import com.zhiyiqianmian.translation.entity.CrossBorderTransferLog;
import com.zhiyiqianmian.translation.mapper.CrossBorderTransferLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 跨境传输策略与审计写入 - 核心服务层
 *
 * 用户策略（来自你的确认）：
 * - 主区域默认 CN
 * - EU/US 为边缘节点缓存（非持久化）
 * - 允许跨境：profile/copywriting/analytics（均要求非个人化/脱敏/聚合约束）
 * - log：禁止持久化，仅允许业务操作日志轻量跨境（storage_mode=cache/none）
 * - 默认法律依据：contract；若用户要求 EU/US 持久化则 contract + consent（通过 extra_json 备注）
 */
@Slf4j
@Service
public class CrossBorderPolicyService {

    public static final String REGION_CN = "CN";

    @Autowired
    private CrossBorderTransferLogMapper transferLogMapper;

    public enum DataType {
        profile, copywriting, analytics, log
    }

    public void recordOrBlock(
            Long userId,
            Long brandId,
            DataType dataType,
            String targetRegion,
            String purpose,
            String dataStatus,
            String legalBasis,
            boolean persistentRequested,
            String payloadForFingerprint
    ) {
        // 主区域默认 CN
        String sourceRegion = REGION_CN;

        // 规则：log 禁止持久化
        if (dataType == DataType.log && persistentRequested) {
            writeLog(userId, brandId, dataType, sourceRegion, targetRegion, legalBasis, purpose, dataStatus,
                    "persistent", "blocked", "log 禁止持久化（仅允许轻量跨境缓存）", payloadForFingerprint, persistentRequested);
            throw new RuntimeException("log 禁止持久化，仅允许业务操作日志轻量跨境缓存");
        }

        // 规则：仅允许指定类型跨境
        if (!(dataType == DataType.profile || dataType == DataType.copywriting || dataType == DataType.analytics || dataType == DataType.log)) {
            writeLog(userId, brandId, dataType, sourceRegion, targetRegion, legalBasis, purpose, dataStatus,
                    "none", "blocked", "数据类型不允许跨境", payloadForFingerprint, persistentRequested);
            throw new RuntimeException("数据类型不允许跨境");
        }

        // EU/US 默认 cache 非持久化；若强制持久化则需 consent 叠加
        String storageMode = persistentRequested ? "persistent" : "cache";
        if ((isEuOrUs(targetRegion)) && persistentRequested) {
            if (!"consent".equalsIgnoreCase(legalBasis) && !"contract+consent".equalsIgnoreCase(legalBasis)) {
                // 仍允许记录，但强制标注需要 consent
                Map<String, Object> extra = new HashMap<>();
                extra.put("note", "EU/US 持久化需在 contract 基础上叠加 consent（双重依据）");
                writeLog(userId, brandId, dataType, sourceRegion, targetRegion, "contract+consent", purpose, dataStatus,
                        storageMode, "blocked", "EU/US 持久化需要 consent 叠加", payloadForFingerprint, persistentRequested, extra);
                throw new RuntimeException("EU/US 持久化需要在 contract 基础上叠加 consent（双重依据）");
            }
        }

        // 默认 legal basis：contract
        String effectiveLegalBasis = (legalBasis == null || legalBasis.isBlank()) ? "contract" : legalBasis;

        writeLog(userId, brandId, dataType, sourceRegion, targetRegion, effectiveLegalBasis, purpose, dataStatus,
                storageMode, "success", null, payloadForFingerprint, persistentRequested);
    }

    private boolean isEuOrUs(String region) {
        if (region == null) return false;
        return "EU".equalsIgnoreCase(region) || "US".equalsIgnoreCase(region);
    }

    private void writeLog(
            Long userId,
            Long brandId,
            DataType dataType,
            String sourceRegion,
            String targetRegion,
            String legalBasis,
            String purpose,
            String dataStatus,
            String storageMode,
            String status,
            String blockedReason,
            String payloadForFingerprint,
            boolean persistentRequested
    ) {
        writeLog(userId, brandId, dataType, sourceRegion, targetRegion, legalBasis, purpose, dataStatus, storageMode,
                status, blockedReason, payloadForFingerprint, persistentRequested, null);
    }

    private void writeLog(
            Long userId,
            Long brandId,
            DataType dataType,
            String sourceRegion,
            String targetRegion,
            String legalBasis,
            String purpose,
            String dataStatus,
            String storageMode,
            String status,
            String blockedReason,
            String payloadForFingerprint,
            boolean persistentRequested,
            Map<String, Object> extra
    ) {
        CrossBorderTransferLog logRow = new CrossBorderTransferLog();
        logRow.setUserId(userId);
        logRow.setBrandId(brandId);
        logRow.setDataType(dataType.name());
        logRow.setSourceRegion(sourceRegion);
        logRow.setTargetRegion(targetRegion);
        logRow.setLegalBasis(legalBasis);
        logRow.setPurpose(purpose);
        logRow.setDataStatus(dataStatus);
        logRow.setStorageMode(storageMode);
        logRow.setSafeguard("Encryption");
        logRow.setPayloadFingerprint(fingerprint(payloadForFingerprint));
        logRow.setTransferredAt(LocalDateTime.now());
        logRow.setStatus(status);
        logRow.setBlockedReason(blockedReason);
        if (extra == null) extra = new HashMap<>();
        extra.put("persistentRequested", persistentRequested);
        logRow.setExtraJson(JSON.toJSONString(extra));
        // 审计日志写入失败（例如表不存在）不影响主业务流程，避免用户环境未建表导致 500
        try {
            transferLogMapper.insert(logRow);
        } catch (Exception e) {
            log.warn("跨境传输审计日志写入失败，将跳过但不影响主流程: {}", e.getMessage());
        }
    }

    /**
     * 计算指纹：SHA-256 -> Base64（不存明文）
     */
    public static String fingerprint(String payload) {
        if (payload == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(dig);
        } catch (Exception e) {
            return null;
        }
    }
}

