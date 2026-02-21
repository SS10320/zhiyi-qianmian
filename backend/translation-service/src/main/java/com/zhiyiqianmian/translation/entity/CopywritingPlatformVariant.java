package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 平台差异化变体（如 Amazon/TikTok/IG 的标题/五点/脚本等）- 数据层
 */
@Data
@TableName("copywriting_platform_variant")
public class CopywritingPlatformVariant {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long assetId;

    private String baseVersion;

    private String platform;

    /**
     * 变体键（如 amazon_title/amazon_bullets/tiktok_script）
     */
    private String variantKey;

    /**
     * 平台约束（JSON）
     */
    private String constraintsJson;

    /**
     * 输出内容（JSON）
     */
    private String outputJson;

    /**
     * 输出文本（用于投放/预览）——加密存储
     */
    private String outputText;

    private LocalDateTime createdAt;
}

