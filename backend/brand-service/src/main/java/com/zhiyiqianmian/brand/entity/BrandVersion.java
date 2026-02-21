package com.zhiyiqianmian.brand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 品牌版本历史实体 - 数据层
 */
@Data
@TableName("brand_version")
public class BrandVersion {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long brandId;

    private String version;

    /**
     * 品牌档案JSON
     */
    private String profileJson;

    /**
     * 变更说明
     */
    private String changeLog;

    private Long createdBy;

    private LocalDateTime createdAt;
}
