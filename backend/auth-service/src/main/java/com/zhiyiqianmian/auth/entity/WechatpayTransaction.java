package com.zhiyiqianmian.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wechatpay_transaction")
public class WechatpayTransaction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String outTradeNo;
    private String transactionId;
    private String tradeState;
    private String payerOpenid;
    private Long amountTotal;
    private String notifyRawJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

