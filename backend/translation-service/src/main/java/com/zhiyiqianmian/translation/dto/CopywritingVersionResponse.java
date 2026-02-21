package com.zhiyiqianmian.translation.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CopywritingVersionResponse {
    private Long id;
    private Long assetId;
    private String version;
    private String title;
    private String contentJson;
    private String contentText; // 返回时解密
    private String inputContextJson;
    private String aiTraceId;
    private Long createdBy;
    private LocalDateTime createdAt;
}

