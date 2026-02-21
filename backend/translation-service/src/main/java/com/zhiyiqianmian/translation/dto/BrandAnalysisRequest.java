package com.zhiyiqianmian.translation.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 品牌分析请求
 */
@Data
public class BrandAnalysisRequest {
    /**
     * 目标市场
     */
    private String targetMarket;

    /**
     * 电商平台列表
     */
    private List<String> platforms;

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 主营类目
     */
    private String mainCategory;

    /**
     * Amazon 平台信息
     */
    private Map<String, Object> amazon;

    /**
     * TikTok Shop 平台信息
     */
    private Map<String, Object> tiktok;

    /**
     * 代表性SKU名称
     */
    private String skuName;

    /**
     * 核心卖点列表
     */
    private List<String> sellingPoints;

    /**
     * 材质/参数/认证
     */
    private String materials;

    /**
     * 运营目标
     */
    private String operationGoal;
}
