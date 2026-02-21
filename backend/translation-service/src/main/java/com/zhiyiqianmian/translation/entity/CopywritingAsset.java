package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文案资产主档 - 数据层
 */
@Data
@TableName("copywriting_asset")
public class CopywritingAsset {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long brandId;

    private String category;

    private String battlefield;

    private String market;

    private String platform;

    private String assetType; // listing_title/bullet_points/description/script/post等

    private String sourceLang;

    private String targetLang;

    private Integer status;

    private String currentVersion;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

