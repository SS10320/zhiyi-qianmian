package com.zhiyiqianmian.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.auth.dto.*;
import com.zhiyiqianmian.auth.entity.*;
import com.zhiyiqianmian.auth.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SaaS 订阅/权限/配额 - 核心服务层（4.1）
 */
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SaasPlanMapper planMapper;
    private final SaasPlanFeatureMapper featureMapper;
    private final SaasPlanQuotaMapper quotaMapper;
    private final UserSubscriptionMapper subscriptionMapper;
    private final UserQuotaUsageMapper usageMapper;
    private final OrgSubscriptionMapper orgSubscriptionMapper;
    private final OrgQuotaUsageMapper orgQuotaUsageMapper;

    public List<PlanDetailResponse> listPlans() {
        List<SaasPlan> plans = planMapper.selectList(new LambdaQueryWrapper<SaasPlan>()
                .eq(SaasPlan::getStatus, 1)
                .orderByAsc(SaasPlan::getId));

        return plans.stream().map(this::toPlanDetail).collect(Collectors.toList());
    }

    public SubscriptionResponse getCurrentSubscription(Long userId) {
        UserSubscription sub = subscriptionMapper.selectOne(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getUserId, userId)
                .eq(UserSubscription::getStatus, "active"));
        if (sub == null) {
            // 默认免费版（不强制落库，便于简化接入）
            SubscriptionResponse r = new SubscriptionResponse();
            r.setUserId(userId);
            r.setPlanCode("free");
            r.setStatus("active");
            r.setStartAt(LocalDateTime.now());
            r.setEndAt(null);
            return r;
        }
        return toSubResp(sub);
    }

    /**
     * 组织级订阅（用于多账号协同计费）
     */
    public SubscriptionResponse getCurrentOrgSubscription(Long orgId) {
        OrgSubscription sub = orgSubscriptionMapper.selectOne(new LambdaQueryWrapper<OrgSubscription>()
                .eq(OrgSubscription::getOrgId, orgId)
                .eq(OrgSubscription::getStatus, "active"));
        if (sub == null) {
            SubscriptionResponse r = new SubscriptionResponse();
            r.setUserId(null);
            r.setPlanCode("free");
            r.setStatus("active");
            r.setStartAt(java.time.LocalDateTime.now());
            r.setEndAt(null);
            return r;
        }
        SubscriptionResponse r = new SubscriptionResponse();
        r.setUserId(null);
        r.setPlanCode(sub.getPlanCode());
        r.setStatus(sub.getStatus());
        r.setStartAt(sub.getStartAt());
        r.setEndAt(sub.getEndAt());
        return r;
    }

    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest req) {
        if (req == null || req.getUserId() == null) throw new RuntimeException("userId is required");
        if (!StringUtils.hasText(req.getPlanCode())) throw new RuntimeException("planCode is required");

        SaasPlan plan = planMapper.selectOne(new LambdaQueryWrapper<SaasPlan>()
                .eq(SaasPlan::getPlanCode, req.getPlanCode()));
        if (plan == null || plan.getStatus() == null || plan.getStatus() != 1) {
            throw new RuntimeException("plan not available");
        }

        // 将现有 active 标记为 cancelled（MVP：简单处理）
        UserSubscription existing = subscriptionMapper.selectOne(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getUserId, req.getUserId())
                .eq(UserSubscription::getStatus, "active"));
        if (existing != null) {
            existing.setStatus("cancelled");
            existing.setUpdatedAt(LocalDateTime.now());
            subscriptionMapper.updateById(existing);
        }

        UserSubscription sub = new UserSubscription();
        sub.setUserId(req.getUserId());
        sub.setPlanCode(req.getPlanCode());
        sub.setStatus("active");
        sub.setStartAt(LocalDateTime.now());
        sub.setAutoRenew(0);

        Integer months = req.getMonths();
        if (months != null && months > 0) {
            sub.setEndAt(LocalDateTime.now().plusMonths(months));
        } else {
            sub.setEndAt(null);
        }
        sub.setCreatedAt(LocalDateTime.now());
        sub.setUpdatedAt(LocalDateTime.now());
        subscriptionMapper.insert(sub);
        return toSubResp(sub);
    }

    public EntitlementCheckResponse checkEntitlement(EntitlementCheckRequest req) {
        if (req == null || req.getUserId() == null) throw new RuntimeException("userId is required");
        if (!StringUtils.hasText(req.getCheckType())) throw new RuntimeException("checkType is required");
        if (!StringUtils.hasText(req.getKey())) throw new RuntimeException("key is required");

        SubscriptionResponse sub = getCurrentSubscription(req.getUserId());
        String planCode = sub.getPlanCode();

        EntitlementCheckResponse resp = new EntitlementCheckResponse();
        resp.setUserId(req.getUserId());
        resp.setPlanCode(planCode);
        resp.setCheckType(req.getCheckType());
        resp.setKey(req.getKey());

        if ("feature".equalsIgnoreCase(req.getCheckType())) {
            boolean ok = isFeatureEnabled(planCode, req.getKey());
            resp.setAllowed(ok);
            resp.setReason(ok ? null : "feature not enabled for plan");
            return resp;
        }

        if ("quota".equalsIgnoreCase(req.getCheckType())) {
            long amount = (req.getAmount() == null || req.getAmount() <= 0) ? 1 : req.getAmount();
            QuotaSnapshot snap = getQuotaSnapshot(planCode, req.getUserId(), req.getKey());
            resp.setLimit(snap.limit);
            resp.setUsed(snap.used);
            resp.setPeriod(snap.period);
            if (snap.limit != null && snap.limit == -1) {
                resp.setAllowed(true);
                return resp;
            }
            boolean ok = snap.limit != null && (snap.used + amount) <= snap.limit;
            resp.setAllowed(ok);
            resp.setReason(ok ? null : "quota exceeded");
            return resp;
        }

        throw new RuntimeException("invalid checkType, expected feature/quota");
    }

    /**
     * 组织级权限/配额校验（不扣减）
     */
    public EntitlementCheckResponse checkEntitlementForOrg(Long orgId, String checkType, String key, Long amount) {
        if (orgId == null) throw new RuntimeException("orgId is required");
        if (!StringUtils.hasText(checkType)) throw new RuntimeException("checkType is required");
        if (!StringUtils.hasText(key)) throw new RuntimeException("key is required");

        SubscriptionResponse sub = getCurrentOrgSubscription(orgId);
        String planCode = sub.getPlanCode();

        EntitlementCheckResponse resp = new EntitlementCheckResponse();
        resp.setUserId(null);
        resp.setPlanCode(planCode);
        resp.setCheckType(checkType);
        resp.setKey(key);

        if ("feature".equalsIgnoreCase(checkType)) {
            boolean ok = isFeatureEnabled(planCode, key);
            resp.setAllowed(ok);
            resp.setReason(ok ? null : "feature not enabled for plan");
            return resp;
        }

        if ("quota".equalsIgnoreCase(checkType)) {
            long a = (amount == null || amount <= 0) ? 1 : amount;
            QuotaSnapshot snap = getOrgQuotaSnapshot(planCode, orgId, key);
            resp.setLimit(snap.limit);
            resp.setUsed(snap.used);
            resp.setPeriod(snap.period);
            if (snap.limit != null && snap.limit == -1) {
                resp.setAllowed(true);
                return resp;
            }
            boolean ok = snap.limit != null && (snap.used + a) <= snap.limit;
            resp.setAllowed(ok);
            resp.setReason(ok ? null : "quota exceeded");
            return resp;
        }

        throw new RuntimeException("invalid checkType, expected feature/quota");
    }

    /**
     * 消耗配额（MVP：用于业务侧在成功调用后扣减）
     */
    @Transactional
    public EntitlementCheckResponse consumeQuota(EntitlementCheckRequest req) {
        EntitlementCheckResponse check = checkEntitlement(req);
        if (!Boolean.TRUE.equals(check.getAllowed())) return check;
        if (!"quota".equalsIgnoreCase(check.getCheckType())) throw new RuntimeException("consume requires checkType=quota");

        long amount = (req.getAmount() == null || req.getAmount() <= 0) ? 1 : req.getAmount();
        if (check.getLimit() != null && check.getLimit() == -1) {
            // 无限配额不记录也可，这里仍可记录（但会增长无意义）；MVP 直接跳过
            return check;
        }

        // upsert usage
        LocalDate[] period = resolvePeriod("monthly");
        LocalDate ps = period[0], pe = period[1];

        UserQuotaUsage usage = usageMapper.selectOne(new LambdaQueryWrapper<UserQuotaUsage>()
                .eq(UserQuotaUsage::getUserId, req.getUserId())
                .eq(UserQuotaUsage::getQuotaKey, req.getKey())
                .eq(UserQuotaUsage::getPeriodStart, ps)
                .eq(UserQuotaUsage::getPeriodEnd, pe));

        if (usage == null) {
            usage = new UserQuotaUsage();
            usage.setUserId(req.getUserId());
            usage.setQuotaKey(req.getKey());
            usage.setPeriod("monthly");
            usage.setPeriodStart(ps);
            usage.setPeriodEnd(pe);
            usage.setUsed(amount);
            usageMapper.insert(usage);
        } else {
            usage.setUsed((usage.getUsed() == null ? 0 : usage.getUsed()) + amount);
            usageMapper.updateById(usage);
        }

        // 回填最新 used
        check.setUsed((check.getUsed() == null ? 0 : check.getUsed()) + amount);
        return check;
    }

    private boolean isFeatureEnabled(String planCode, String featureKey) {
        SaasPlanFeature f = featureMapper.selectOne(new LambdaQueryWrapper<SaasPlanFeature>()
                .eq(SaasPlanFeature::getPlanCode, planCode)
                .eq(SaasPlanFeature::getFeatureKey, featureKey));
        return f != null && f.getEnabled() != null && f.getEnabled() == 1;
    }

    private QuotaSnapshot getQuotaSnapshot(String planCode, Long userId, String quotaKey) {
        SaasPlanQuota q = quotaMapper.selectOne(new LambdaQueryWrapper<SaasPlanQuota>()
                .eq(SaasPlanQuota::getPlanCode, planCode)
                .eq(SaasPlanQuota::getQuotaKey, quotaKey));
        if (q == null) {
            return new QuotaSnapshot(null, 0L, null);
        }

        String period = q.getPeriod();
        if (!StringUtils.hasText(period) || "none".equalsIgnoreCase(period)) {
            return new QuotaSnapshot(q.getQuotaLimit(), 0L, period);
        }

        LocalDate[] p = resolvePeriod(period);
        UserQuotaUsage usage = usageMapper.selectOne(new LambdaQueryWrapper<UserQuotaUsage>()
                .eq(UserQuotaUsage::getUserId, userId)
                .eq(UserQuotaUsage::getQuotaKey, quotaKey)
                .eq(UserQuotaUsage::getPeriodStart, p[0])
                .eq(UserQuotaUsage::getPeriodEnd, p[1]));
        long used = usage == null || usage.getUsed() == null ? 0L : usage.getUsed();
        return new QuotaSnapshot(q.getQuotaLimit(), used, period);
    }

    private QuotaSnapshot getOrgQuotaSnapshot(String planCode, Long orgId, String quotaKey) {
        SaasPlanQuota q = quotaMapper.selectOne(new LambdaQueryWrapper<SaasPlanQuota>()
                .eq(SaasPlanQuota::getPlanCode, planCode)
                .eq(SaasPlanQuota::getQuotaKey, quotaKey));
        if (q == null) {
            return new QuotaSnapshot(null, 0L, null);
        }

        String period = q.getPeriod();
        if (!StringUtils.hasText(period) || "none".equalsIgnoreCase(period)) {
            return new QuotaSnapshot(q.getQuotaLimit(), 0L, period);
        }

        LocalDate[] p = resolvePeriod(period);
        OrgQuotaUsage usage = orgQuotaUsageMapper.selectOne(new LambdaQueryWrapper<OrgQuotaUsage>()
                .eq(OrgQuotaUsage::getOrgId, orgId)
                .eq(OrgQuotaUsage::getQuotaKey, quotaKey)
                .eq(OrgQuotaUsage::getPeriodStart, p[0])
                .eq(OrgQuotaUsage::getPeriodEnd, p[1]));
        long used = usage == null || usage.getUsed() == null ? 0L : usage.getUsed();
        return new QuotaSnapshot(q.getQuotaLimit(), used, period);
    }

    private LocalDate[] resolvePeriod(String period) {
        if ("monthly".equalsIgnoreCase(period)) {
            LocalDate now = LocalDate.now();
            LocalDate start = now.with(TemporalAdjusters.firstDayOfMonth());
            LocalDate end = now.with(TemporalAdjusters.lastDayOfMonth());
            return new LocalDate[]{start, end};
        }
        // fallback：按月
        LocalDate now = LocalDate.now();
        return new LocalDate[]{now.with(TemporalAdjusters.firstDayOfMonth()), now.with(TemporalAdjusters.lastDayOfMonth())};
    }

    private PlanDetailResponse toPlanDetail(SaasPlan p) {
        PlanDetailResponse r = new PlanDetailResponse();
        r.setPlanCode(p.getPlanCode());
        r.setPlanName(p.getPlanName());
        r.setDescription(p.getDescription());
        r.setStatus(p.getStatus());

        List<SaasPlanFeature> fs = featureMapper.selectList(new LambdaQueryWrapper<SaasPlanFeature>()
                .eq(SaasPlanFeature::getPlanCode, p.getPlanCode())
                .eq(SaasPlanFeature::getEnabled, 1));
        r.setEnabledFeatures(fs.stream().map(SaasPlanFeature::getFeatureKey).collect(Collectors.toList()));

        List<SaasPlanQuota> qs = quotaMapper.selectList(new LambdaQueryWrapper<SaasPlanQuota>()
                .eq(SaasPlanQuota::getPlanCode, p.getPlanCode()));
        Map<String, PlanDetailResponse.Quota> qm = new LinkedHashMap<>();
        for (SaasPlanQuota q : qs) {
            PlanDetailResponse.Quota qd = new PlanDetailResponse.Quota();
            qd.setLimit(q.getQuotaLimit());
            qd.setPeriod(q.getPeriod());
            qm.put(q.getQuotaKey(), qd);
        }
        r.setQuotas(qm);
        return r;
    }

    private SubscriptionResponse toSubResp(UserSubscription sub) {
        SubscriptionResponse r = new SubscriptionResponse();
        r.setUserId(sub.getUserId());
        r.setPlanCode(sub.getPlanCode());
        r.setStatus(sub.getStatus());
        r.setStartAt(sub.getStartAt());
        r.setEndAt(sub.getEndAt());
        return r;
    }

    private record QuotaSnapshot(Long limit, Long used, String period) {}
}

