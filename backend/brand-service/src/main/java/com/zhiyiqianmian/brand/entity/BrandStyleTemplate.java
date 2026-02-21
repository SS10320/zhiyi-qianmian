package com.zhiyiqianmian.brand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 品牌风格模板实体 - 数据层
 */
@Data
@TableName("brand_style_template")
public class BrandStyleTemplate {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String templateName;

    private String styleType;

    private String industry;

    /**
     * 模板JSON
     */
    private String templateJson;

    private String description;

    /**
     * 是否系统模板：0-否，1-是
     */
    private Integer isSystem;

    private Integer usageCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
