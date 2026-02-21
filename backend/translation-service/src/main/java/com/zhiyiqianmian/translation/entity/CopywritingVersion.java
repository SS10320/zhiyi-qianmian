package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文案版本历史 - 数据层
 */
@Data
@TableName("copywriting_version")
public class CopywritingVersion {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long assetId;

    private String version;

    private String title;

    /**
     * 结构化内容（JSON）
     */
    private String contentJson;

    /**
     * 扁平文本（用于检索/预览）——加密存储
     */
    private String contentText;

    /**
     * 生成输入/上下文（JSON）
     */
    private String inputContextJson;

    private String aiTraceId;

    private Long createdBy;

    private LocalDateTime createdAt;
}

