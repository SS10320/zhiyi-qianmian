package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("trademark_registry")
public class TrademarkRegistry {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String nameNorm;
    private String jurisdiction;
    private String niceClass;
    private String status;
    private String owner;
    private String registrationNo;
    private LocalDate firstUseDate;
    private String source;
    private String extraJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

