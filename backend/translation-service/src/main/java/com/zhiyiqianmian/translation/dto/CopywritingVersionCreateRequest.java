package com.zhiyiqianmian.translation.dto;

import lombok.Data;

@Data
public class CopywritingVersionCreateRequest {
    private Long assetId;
    private String version;
    private String title;
    private String contentJson;
    private String contentText; // 将加密存储
    private String inputContextJson;
    private String aiTraceId;
    private Long createdBy;
}

