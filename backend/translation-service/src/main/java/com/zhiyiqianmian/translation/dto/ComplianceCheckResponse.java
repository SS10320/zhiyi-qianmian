package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.util.List;

/**
 * 合规校验响应DTO
 */
@Data
public class ComplianceCheckResponse {
    /**
     * 是否合规
     */
    private Boolean isCompliant;

    /**
     * 合规评分（0-100）
     */
    private Integer complianceScore;

    /**
     * 合规等级
     */
    private String complianceLevel;  // 完全合规/基本合规/部分违规/严重违规

    /**
     * 违规列表
     */
    private List<Violation> violations;

    /**
     * 警告列表
     */
    private List<Warning> warnings;

    /**
     * 修复建议
     */
    private String fixSuggestion;

    @Data
    public static class Violation {
        /**
         * 违规类型
         */
        private String type;  // forbidden_word/restricted_word/required_word_missing

        /**
         * 违规位置 [start, end]
         */
        private List<Integer> position;

        /**
         * 违规文本
         */
        private String violatedText;

        /**
         * 规则ID
         */
        private Long ruleId;

        /**
         * 规则编码
         */
        private String ruleCode;

        /**
         * 严重程度
         */
        private String severity;  // high/medium/low

        /**
         * 违规原因
         */
        private String reason;

        /**
         * 修复建议
         */
        private String suggestion;

        /**
         * 替代表述
         */
        private String replacementTerm;

        /**
         * 法规来源
         */
        private String regulationSource;
    }

    @Data
    public static class Warning {
        /**
         * 警告类型
         */
        private String type;

        /**
         * 警告文本
         */
        private String text;

        /**
         * 警告消息
         */
        private String message;

        /**
         * 建议
         */
        private String suggestion;
    }
}
