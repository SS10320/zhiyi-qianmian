package com.zhiyiqianmian.translation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.translation.dto.TrademarkSearchRequest;
import com.zhiyiqianmian.translation.dto.TrademarkSearchResponse;
import com.zhiyiqianmian.translation.entity.TrademarkRegistry;
import com.zhiyiqianmian.translation.mapper.TrademarkRegistryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 商标冲突检索 - 核心服务层（MVP：本地库检索 + 相似度评分）
 */
@Service
@RequiredArgsConstructor
public class TrademarkSearchService {

    private final TrademarkRegistryMapper trademarkRegistryMapper;

    private static final Pattern NON_WORD = Pattern.compile("[^\\p{IsAlphabetic}\\p{IsDigit}\\u4e00-\\u9fa5]+");

    public TrademarkSearchResponse search(TrademarkSearchRequest req) {
        String q = req.getQuery();
        if (!StringUtils.hasText(q)) throw new RuntimeException("query is required");
        String qn = normalize(q);

        int limit = (req.getLimit() == null || req.getLimit() <= 0) ? 20 : Math.min(req.getLimit(), 100);

        LambdaQueryWrapper<TrademarkRegistry> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(req.getJurisdiction())) {
            w.eq(TrademarkRegistry::getJurisdiction, req.getJurisdiction());
        }
        if (StringUtils.hasText(req.getNiceClass())) {
            w.like(TrademarkRegistry::getNiceClass, req.getNiceClass());
        }

        // MVP：用 like(name_norm) 做候选集；再在内存里算相似度排序
        w.and(x -> x.like(TrademarkRegistry::getNameNorm, qn)
                .or()
                .like(TrademarkRegistry::getName, q));

        List<TrademarkRegistry> candidates = trademarkRegistryMapper.selectList(w);

        List<TrademarkSearchResponse.Hit> hits = candidates.stream()
                .map(t -> toHit(qn, t))
                .sorted(Comparator.comparing(TrademarkSearchResponse.Hit::getSimilarity).reversed())
                .limit(limit)
                .collect(Collectors.toList());

        TrademarkSearchResponse resp = new TrademarkSearchResponse();
        resp.setQuery(q);
        resp.setQueryNormalized(qn);
        resp.setJurisdiction(req.getJurisdiction());
        resp.setNiceClass(req.getNiceClass());
        resp.setHits(hits);
        return resp;
    }

    private TrademarkSearchResponse.Hit toHit(String qn, TrademarkRegistry t) {
        String tn = StringUtils.hasText(t.getNameNorm()) ? t.getNameNorm() : normalize(t.getName());
        double sim = similarity(qn, tn);

        TrademarkSearchResponse.Hit h = new TrademarkSearchResponse.Hit();
        h.setId(t.getId());
        h.setName(t.getName());
        h.setJurisdiction(t.getJurisdiction());
        h.setNiceClass(t.getNiceClass());
        h.setStatus(t.getStatus());
        h.setOwner(t.getOwner());
        h.setRegistrationNo(t.getRegistrationNo());
        h.setSimilarity(sim);

        String level;
        String reason;
        if (sim >= 0.92) {
            level = "high";
            reason = "高度相似/近似同名，建议更名或进行法域与分类的深度检索";
        } else if (sim >= 0.80) {
            level = "medium";
            reason = "相似度较高，建议增加独特性元素或进一步核查尼斯分类与在先权利";
        } else {
            level = "low";
            reason = "相似度较低（仅供初筛），仍建议在目标法域做正式检索";
        }
        h.setConflictLevel(level);
        h.setReason(reason);
        return h;
    }

    /**
     * 规范化：小写、去空白/符号（中文保留）
     */
    public static String normalize(String s) {
        if (s == null) return null;
        String x = s.trim().toLowerCase(Locale.ROOT);
        x = NON_WORD.matcher(x).replaceAll("");
        return x;
    }

    /**
     * 简化相似度：1 - LevenshteinDistance/maxLen
     */
    public static double similarity(String a, String b) {
        if (a == null || b == null) return 0.0;
        if (a.equals(b)) return 1.0;
        int max = Math.max(a.length(), b.length());
        if (max == 0) return 1.0;
        int dist = levenshtein(a, b);
        return Math.max(0.0, 1.0 - (double) dist / (double) max);
    }

    private static int levenshtein(String a, String b) {
        int n = a.length(), m = b.length();
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[m];
    }
}

