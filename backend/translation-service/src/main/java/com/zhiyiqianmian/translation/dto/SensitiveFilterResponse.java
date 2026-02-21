package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.util.List;

@Data
public class SensitiveFilterResponse {
    private Boolean hasSensitive;
    private String maskedText;
    private List<Hit> hits;

    @Data
    public static class Hit {
        /**
         * pii_email/pii_phone/pii_idcard/pii_address/compliance_word
         */
        private String type;
        private String matchedText;
        private Integer start;
        private Integer end;
        private String suggestion;
        private String ruleCode;
        private String severity;
    }
}

