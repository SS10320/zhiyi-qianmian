package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据主体请求（DSAR）- 数据层
 */
@Data
@TableName("data_subject_request")
public class DataSubjectRequest {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String requestType; // export/delete/rectify/access/opt_out

    private String status; // pending/in_progress/completed/rejected

    private String market;

    private String reason;

    private LocalDateTime requestedAt;

    private LocalDateTime completedAt;

    private String resultLocation;

    private String resultHash;

    private String extraJson;
}

