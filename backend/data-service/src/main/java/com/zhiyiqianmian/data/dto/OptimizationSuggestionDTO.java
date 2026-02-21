package com.zhiyiqianmian.data.dto;

import lombok.Data;

import java.util.Map;

/**
 * 优化建议DTO
 */
@Data
public class OptimizationSuggestionDTO {
    private Long id;
    private String suggestionType;
    private String suggestionCategory;
    private String suggestionTitle;
    private String suggestionContent;
    private String suggestionLevel;
    private Map<String, Object> dataBasis;
    private Integer status;
}
