package com.zhiyiqianmian.translation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.common.security.AesGcmCrypto;
import com.zhiyiqianmian.common.security.CryptoKeyProvider;
import com.zhiyiqianmian.translation.dto.*;
import com.zhiyiqianmian.translation.entity.CopywritingAsset;
import com.zhiyiqianmian.translation.entity.CopywritingPlatformVariant;
import com.zhiyiqianmian.translation.entity.CopywritingVersion;
import com.zhiyiqianmian.translation.mapper.CopywritingAssetMapper;
import com.zhiyiqianmian.translation.mapper.CopywritingPlatformVariantMapper;
import com.zhiyiqianmian.translation.mapper.CopywritingVersionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 文案版本业务服务 - 核心服务层
 *
 * 加密策略：
 * - copywriting_version.content_text：AES-256-GCM 加密存储
 * - copywriting_platform_variant.output_text：AES-256-GCM 加密存储
 *
 * 跨境审计策略：
 * - 创建平台变体视为“copywriting 核心业务数据跨境至目标市场节点缓存”
 */
@Service
@RequiredArgsConstructor
public class CopywritingService {

    private final CopywritingAssetMapper assetMapper;
    private final CopywritingVersionMapper versionMapper;
    private final CopywritingPlatformVariantMapper variantMapper;
    private final CrossBorderPolicyService crossBorderPolicyService;

    private SecretKey key() {
        return CryptoKeyProvider.getAesKey();
    }

    private String aadForAsset(Long assetId) {
        return "copywriting:asset:" + assetId;
    }

    private String aadForVariant(Long assetId, String baseVersion, String variantKey) {
        return "copywriting:variant:" + assetId + ":" + baseVersion + ":" + variantKey;
    }

    @Transactional
    public CopywritingAssetResponse createAsset(CopywritingAssetCreateRequest req) {
        CopywritingAsset a = new CopywritingAsset();
        a.setUserId(req.getUserId());
        a.setBrandId(req.getBrandId());
        a.setCategory(req.getCategory());
        a.setBattlefield(req.getBattlefield());
        a.setMarket(req.getMarket());
        a.setPlatform(req.getPlatform());
        a.setAssetType(req.getAssetType());
        a.setSourceLang(req.getSourceLang());
        a.setTargetLang(req.getTargetLang());
        a.setStatus(1);
        a.setCurrentVersion("1.0.0");
        a.setCreatedAt(LocalDateTime.now());
        a.setUpdatedAt(LocalDateTime.now());
        assetMapper.insert(a);

        return toAssetResp(a);
    }

    public CopywritingAssetResponse getAsset(Long id) {
        CopywritingAsset a = assetMapper.selectById(id);
        if (a == null) return null;
        return toAssetResp(a);
    }

    @Transactional
    public CopywritingVersionResponse createVersion(CopywritingVersionCreateRequest req) {
        CopywritingAsset a = assetMapper.selectById(req.getAssetId());
        if (a == null) throw new RuntimeException("asset not found");

        CopywritingVersion v = new CopywritingVersion();
        v.setAssetId(req.getAssetId());
        v.setVersion(req.getVersion());
        v.setTitle(req.getTitle());
        v.setContentJson(req.getContentJson());
        v.setContentText(AesGcmCrypto.encryptToBase64(key(), req.getContentText(), aadForAsset(req.getAssetId())));
        v.setInputContextJson(req.getInputContextJson());
        v.setAiTraceId(req.getAiTraceId());
        v.setCreatedBy(req.getCreatedBy());
        v.setCreatedAt(LocalDateTime.now());
        versionMapper.insert(v);

        // 更新资产当前版本（若传入版本不为空）
        if (req.getVersion() != null && !req.getVersion().isBlank()) {
            a.setCurrentVersion(req.getVersion());
            a.setUpdatedAt(LocalDateTime.now());
            assetMapper.updateById(a);
        }

        return toVersionResp(v);
    }

    public List<CopywritingVersionResponse> listVersions(Long assetId) {
        List<CopywritingVersion> list = versionMapper.selectList(
                new LambdaQueryWrapper<CopywritingVersion>()
                        .eq(CopywritingVersion::getAssetId, assetId)
                        .orderByDesc(CopywritingVersion::getCreatedAt)
        );
        return list.stream().map(this::toVersionResp).collect(Collectors.toList());
    }

    @Transactional
    public CopywritingVariantResponse createVariant(CopywritingVariantCreateRequest req) {
        CopywritingAsset a = assetMapper.selectById(req.getAssetId());
        if (a == null) throw new RuntimeException("asset not found");

        // 记录跨境审计：copywriting | CN→{market} | contract | purpose | 脱敏 | cache
        String targetRegion = normalizeRegion(a.getMarket());
        String purpose = (a.getMarket() == null ? "" : a.getMarket()) + "市场文案平台适配输出";
        String payloadForFp = Objects.toString(req.getOutputText(), req.getOutputJson());
        crossBorderPolicyService.recordOrBlock(
                a.getUserId(),
                a.getBrandId(),
                CrossBorderPolicyService.DataType.copywriting,
                targetRegion,
                purpose,
                "masked",
                "contract",
                false,
                payloadForFp
        );

        CopywritingPlatformVariant pv = new CopywritingPlatformVariant();
        pv.setAssetId(req.getAssetId());
        pv.setBaseVersion(req.getBaseVersion());
        pv.setPlatform(req.getPlatform());
        pv.setVariantKey(req.getVariantKey());
        pv.setConstraintsJson(req.getConstraintsJson());
        pv.setOutputJson(req.getOutputJson());
        pv.setOutputText(AesGcmCrypto.encryptToBase64(key(), req.getOutputText(),
                aadForVariant(req.getAssetId(), req.getBaseVersion(), req.getVariantKey())));
        pv.setCreatedAt(LocalDateTime.now());
        variantMapper.insert(pv);

        return toVariantResp(pv);
    }

    public List<CopywritingVariantResponse> listVariants(Long assetId, String baseVersion) {
        List<CopywritingPlatformVariant> list = variantMapper.selectList(
                new LambdaQueryWrapper<CopywritingPlatformVariant>()
                        .eq(CopywritingPlatformVariant::getAssetId, assetId)
                        .eq(baseVersion != null && !baseVersion.isBlank(), CopywritingPlatformVariant::getBaseVersion, baseVersion)
                        .orderByDesc(CopywritingPlatformVariant::getCreatedAt)
        );
        return list.stream().map(this::toVariantResp).collect(Collectors.toList());
    }

    private String normalizeRegion(String market) {
        if (market == null || market.isBlank()) return "UNKNOWN";
        String m = market.trim().toUpperCase();
        // 兼容常用市场/区域
        if (m.startsWith("EU")) return "EU";
        if (m.startsWith("US") || m.startsWith("USA")) return "US";
        if (m.startsWith("CN")) return "CN";
        if (m.startsWith("JP")) return "JP";
        if (m.startsWith("UK")) return "UK";
        return m;
    }

    private CopywritingAssetResponse toAssetResp(CopywritingAsset a) {
        CopywritingAssetResponse r = new CopywritingAssetResponse();
        r.setId(a.getId());
        r.setUserId(a.getUserId());
        r.setBrandId(a.getBrandId());
        r.setCategory(a.getCategory());
        r.setBattlefield(a.getBattlefield());
        r.setMarket(a.getMarket());
        r.setPlatform(a.getPlatform());
        r.setAssetType(a.getAssetType());
        r.setSourceLang(a.getSourceLang());
        r.setTargetLang(a.getTargetLang());
        r.setStatus(a.getStatus());
        r.setCurrentVersion(a.getCurrentVersion());
        r.setCreatedAt(a.getCreatedAt());
        r.setUpdatedAt(a.getUpdatedAt());
        return r;
    }

    private CopywritingVersionResponse toVersionResp(CopywritingVersion v) {
        CopywritingVersionResponse r = new CopywritingVersionResponse();
        r.setId(v.getId());
        r.setAssetId(v.getAssetId());
        r.setVersion(v.getVersion());
        r.setTitle(v.getTitle());
        r.setContentJson(v.getContentJson());
        r.setContentText(AesGcmCrypto.decryptFromBase64(key(), v.getContentText(), aadForAsset(v.getAssetId())));
        r.setInputContextJson(v.getInputContextJson());
        r.setAiTraceId(v.getAiTraceId());
        r.setCreatedBy(v.getCreatedBy());
        r.setCreatedAt(v.getCreatedAt());
        return r;
    }

    private CopywritingVariantResponse toVariantResp(CopywritingPlatformVariant pv) {
        CopywritingVariantResponse r = new CopywritingVariantResponse();
        r.setId(pv.getId());
        r.setAssetId(pv.getAssetId());
        r.setBaseVersion(pv.getBaseVersion());
        r.setPlatform(pv.getPlatform());
        r.setVariantKey(pv.getVariantKey());
        r.setConstraintsJson(pv.getConstraintsJson());
        r.setOutputJson(pv.getOutputJson());
        r.setOutputText(AesGcmCrypto.decryptFromBase64(key(), pv.getOutputText(),
                aadForVariant(pv.getAssetId(), pv.getBaseVersion(), pv.getVariantKey())));
        r.setCreatedAt(pv.getCreatedAt());
        return r;
    }
}

