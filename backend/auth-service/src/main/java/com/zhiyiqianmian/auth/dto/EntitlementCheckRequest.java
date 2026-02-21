package com.zhiyiqianmian.auth.dto;

import lombok.Data;

@Data
public class EntitlementCheckRequest {
    private Long userId;
    /**
     * 功能键（feature）或配额键（quota）
     */
    private String key;
    /**
     * checkType=feature/quota
     */
    private String checkType;
    /**
     * 当 checkType=quota 时，计划消耗量（默认 1）
     */
    private Long amount;
}

