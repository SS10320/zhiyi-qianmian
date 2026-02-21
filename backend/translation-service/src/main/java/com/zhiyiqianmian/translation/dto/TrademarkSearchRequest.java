package com.zhiyiqianmian.translation.dto;

import lombok.Data;

@Data
public class TrademarkSearchRequest {
    /**
     * 待检索的名称（品牌名/店铺名/系列名/文案中提取的候选词）
     */
    private String query;

    /**
     * 目标法域/国家/地区（US/EU/CN/JP 等，可空）
     */
    private String jurisdiction;

    /**
     * 尼斯分类（可空）
     */
    private String niceClass;

    /**
     * 返回条数（默认 20）
     */
    private Integer limit;
}

