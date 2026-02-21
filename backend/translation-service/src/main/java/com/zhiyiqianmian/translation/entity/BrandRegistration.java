package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 品牌登记实体
 */
@Data
@TableName("brand_registration")
public class BrandRegistration {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 关联的品牌ID（如果创建了品牌）
     */
    private Long brandId;

    /**
     * 目标市场
     */
    private String targetMarket;

    /**
     * 电商平台列表（JSON字符串）
     */
    private String platforms;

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
     * 代表性SKU名称
     */
    private String skuName;

    /**
     * 核心卖点列表（JSON字符串）
     */
    private String sellingPoints;

    /**
     * 材质/参数/认证
     */
    private String materials;

    /**
     * 运营目标
     */
    private String operationGoal;

    /**
     * Amazon平台信息（JSON字符串）
     */
    private String amazonInfo;

    /**
     * TikTok Shop平台信息（JSON字符串）
     */
    private String tiktokInfo;

    /**
     * AI判断的战场类型
     */
    private String battlefield;

    /**
     * 战场类型中文名称
     */
    private String battlefieldLabel;

    /**
     * AI判断置信度
     */
    private Double confidence;

    /**
     * AI判定依据
     */
    private String reasoning;

    /**
     * 系统启用的生成策略列表（JSON字符串）
     */
    private String strategies;

    /**
     * 合规提示
     */
    private String complianceTips;

    /**
     * 状态：0-草稿，1-已提交，2-已确认
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
