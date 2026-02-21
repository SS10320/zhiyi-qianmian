package com.zhiyiqianmian.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.auth.dto.FeatureFlagCheckRequest;
import com.zhiyiqianmian.auth.dto.UserFeedbackCreateRequest;
import com.zhiyiqianmian.auth.entity.FeatureFlag;
import com.zhiyiqianmian.auth.entity.UserFeedback;
import com.zhiyiqianmian.auth.mapper.FeatureFlagMapper;
import com.zhiyiqianmian.auth.mapper.UserFeedbackMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 迭代反馈机制：功能灰度 + 用户反馈
 */
@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    private final FeatureFlagMapper featureFlagMapper;
    private final UserFeedbackMapper userFeedbackMapper;

    /**
     * 灰度开关检查（MVP：按 userId）
     */
    public boolean isEnabledForUser(FeatureFlagCheckRequest req) {
        if (req == null || !StringUtils.hasText(req.getFlagKey())) {
            throw new RuntimeException("flagKey is required");
        }
        FeatureFlag flag = featureFlagMapper.selectOne(new LambdaQueryWrapper<FeatureFlag>()
                .eq(FeatureFlag::getFlagKey, req.getFlagKey()));
        if (flag == null) {
            return false;
        }
        if (flag.getEnabled() != null && flag.getEnabled() == 1 && !"percent".equalsIgnoreCase(flag.getStrategyType())
                && !"user_list".equalsIgnoreCase(flag.getStrategyType())) {
            // 全量开
            return true;
        }
        Long userId = req.getUserId();
        String strategy = flag.getStrategyType();
        if ("percent".equalsIgnoreCase(strategy)) {
            int p = flag.getPercent() == null ? 0 : flag.getPercent();
            if (p <= 0) return false;
            if (p >= 100) return true;
            // 简化：如果有 userId，用 deterministic hash；否则随机
            int bucket;
            if (userId != null) {
                bucket = Math.floorMod(userId.hashCode(), 100);
            } else {
                bucket = ThreadLocalRandom.current().nextInt(100);
            }
            return bucket < p;
        }
        if ("user_list".equalsIgnoreCase(strategy) && userId != null && StringUtils.hasText(flag.getUserList())) {
            List<String> ids = Arrays.asList(flag.getUserList().split(","));
            return ids.contains(String.valueOf(userId));
        }
        return flag.getEnabled() != null && flag.getEnabled() == 1;
    }

    /**
     * 用户反馈写入
     */
    @Transactional
    public void submitFeedback(UserFeedbackCreateRequest req) {
        if (req == null || !StringUtils.hasText(req.getContent())) {
            throw new RuntimeException("feedback content is required");
        }
        UserFeedback f = new UserFeedback();
        f.setUserId(req.getUserId());
        f.setOrgId(req.getOrgId());
        f.setFeatureKey(req.getFeatureKey());
        f.setScene(req.getScene());
        f.setRating(req.getRating());
        f.setFeedbackType(StringUtils.hasText(req.getFeedbackType()) ? req.getFeedbackType() : "general");
        f.setContent(req.getContent());
        f.setMetaJson(req.getMetaJson());
        f.setCreatedAt(LocalDateTime.now());
        userFeedbackMapper.insert(f);
    }
}

