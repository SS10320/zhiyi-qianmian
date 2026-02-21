package com.zhiyiqianmian.translation.dto;

import lombok.Data;
import java.util.List;

/**
 * 品牌分析响应
 */
@Data
public class BrandAnalysisResponse {
    /**
     * 战场类型代码
     */
    private String battlefield;

    /**
     * 战场类型中文名称
     */
    private String battlefieldLabel;

    /**
     * 置信度 (0-1)
     */
    private Double confidence;

    /**
     * 判定依据（用户可读的解释）
     */
    private String reasoning;

    /**
     * 系统将自动启用的生成策略列表
     */
    private List<String> strategies;

    /**
     * 合规提示（如适用）
     */
    private String complianceTips;

    /**
     * 品牌ID（如果保存了品牌信息）
     */
    private Long brandId;
}
