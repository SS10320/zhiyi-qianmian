package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 转译记录实体 - 数据层
 */
@Data
@TableName("translation_record")
public class TranslationRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long brandId;

    private String sourceText;

    private String translatedText;

    private String sourceLang;

    private String targetLang;

    /**
     * 状态：0-处理中，1-成功，2-失败
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
