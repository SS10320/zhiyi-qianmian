package com.zhiyiqianmian.auth.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PlanDetailResponse {
    private String planCode;
    private String planName;
    private String description;
    private Integer status;
    private List<String> enabledFeatures;
    /**
     * quotaKey -> {limit, period}
     */
    private Map<String, Quota> quotas;

    @Data
    public static class Quota {
        private Long limit;
        private String period;
    }
}

