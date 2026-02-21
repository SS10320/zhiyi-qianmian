package com.zhiyiqianmian.brand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 品牌实体 - 数据层
 */
@Data
@TableName("brand")
public class Brand {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String style;

    private String description;

    /**
     * 品牌档案JSON（完整Schema）
     */
    private String profileJson;

    /**
     * 当前版本号
     */
    private String currentVersion;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 是否默认品牌：0-否，1-是
     */
    private Integer isDefault;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
