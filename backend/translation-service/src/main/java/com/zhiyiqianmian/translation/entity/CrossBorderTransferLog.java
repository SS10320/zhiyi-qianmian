package com.zhiyiqianmian.translation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 跨境传输审计记录 - 数据层
 */
@Data
@TableName("cross_border_transfer_log")
public class CrossBorderTransferLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long brandId;

    private String dataType; // profile/copywriting/analytics/log

    private String sourceRegion; // CN

    private String targetRegion; // EU/US/JP/SEA...

    private String legalBasis; // contract/consent

    private String purpose;

    private String dataStatus; // masked/unmasked/aggregated

    private String storageMode; // cache/persistent/none

    private String safeguard; // Encryption/SCC...

    private String payloadFingerprint;

    private LocalDateTime transferredAt;

    private String status; // success/blocked/failed

    private String blockedReason;

    private String extraJson;
}

