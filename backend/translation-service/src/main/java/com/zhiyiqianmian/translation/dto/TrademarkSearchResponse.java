package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.util.List;

@Data
public class TrademarkSearchResponse {
    private String query;
    private String queryNormalized;
    private String jurisdiction;
    private String niceClass;
    private List<Hit> hits;

    @Data
    public static class Hit {
        private Long id;
        private String name;
        private String jurisdiction;
        private String niceClass;
        private String status;
        private String owner;
        private String registrationNo;
        /**
         * 相似度（0-1）
         */
        private Double similarity;
        /**
         * 冲突级别：low/medium/high
         */
        private String conflictLevel;
        private String reason;
    }
}

