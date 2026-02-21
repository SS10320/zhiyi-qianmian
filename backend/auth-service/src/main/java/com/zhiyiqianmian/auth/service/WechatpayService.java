package com.zhiyiqianmian.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiyiqianmian.auth.config.WechatpayProperties;
import com.zhiyiqianmian.auth.entity.BillingOrder;
import com.zhiyiqianmian.auth.entity.WechatpayTransaction;
import com.zhiyiqianmian.auth.mapper.BillingOrderMapper;
import com.zhiyiqianmian.auth.mapper.WechatpayTransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 微信支付 V3（占位实现）
 * 当前版本先专注于认证/授权与数据库迁移，支付模块在未配置完整证书/SDK 时
 * 仅保留「回调结果存档」能力，预下单接口暂时返回空。
 */
@Service
@RequiredArgsConstructor
public class WechatpayService {

    private final WechatpayProperties props;
    private final BillingOrderMapper billingOrderMapper;
    private final WechatpayTransactionMapper transactionMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 创建计费订单并发起微信 NATIVE 预下单
     */
    @Transactional
    public Object createNativePrepay(Long orgId, Long userId, String bizType, String bizRef, Long amountCents, String description) {
        // 为了让认证服务顺利启动，目前先不真正调用微信支付 SDK，只写一条占位日志/记录
        if (orgId == null || userId == null) throw new RuntimeException("orgId/userId required");
        if (!StringUtils.hasText(bizType)) throw new RuntimeException("bizType required");
        if (amountCents == null || amountCents <= 0) throw new RuntimeException("amountCents required");

        String orderNo = "BO" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        BillingOrder o = new BillingOrder();
        o.setOrderNo(orderNo);
        o.setOrgId(orgId);
        o.setUserId(userId);
        o.setBizType(bizType);
        o.setBizRef(bizRef);
        o.setAmountCents(amountCents);
        o.setCurrency("CNY");
        o.setChannel("wechatpay");
        o.setStatus("created");
        o.setCreatedAt(LocalDateTime.now());
        billingOrderMapper.insert(o);

        // 暂时返回一个简单的占位对象，后续接入微信 SDK 时再替换
        return new Object();
    }

    /**
     * 支付回调（回调内容通常需要解密，SDK 侧可通过 verifier 进行验签；此处先做“存档 + 状态更新”）
     *
     * 注意：真正的验签/解密应使用平台证书验证器 + APIv3Key 解密 resource.ciphertext。
     * 这里为了先跑通链路，要求上游网关/回调前置已完成验签与解密（或后续补全）。
     */
    @Transactional
    public void handleNotifyDecryptedJson(String decryptedJson) {
        try {
            JsonNode root = objectMapper.readTree(decryptedJson.getBytes(StandardCharsets.UTF_8));
            String outTradeNo = root.path("out_trade_no").asText(null);
            String transactionId = root.path("transaction_id").asText(null);
            String tradeState = root.path("trade_state").asText(null);
            long amountTotal = root.path("amount").path("total").asLong(0);
            String openid = root.path("payer").path("openid").asText(null);

            if (!StringUtils.hasText(outTradeNo)) throw new RuntimeException("notify missing out_trade_no");

            WechatpayTransaction tx = transactionMapper.selectOne(new LambdaQueryWrapper<WechatpayTransaction>()
                    .eq(WechatpayTransaction::getOutTradeNo, outTradeNo));
            if (tx == null) {
                tx = new WechatpayTransaction();
                tx.setOutTradeNo(outTradeNo);
                tx.setCreatedAt(LocalDateTime.now());
            }
            tx.setTransactionId(transactionId);
            tx.setTradeState(tradeState);
            tx.setAmountTotal(amountTotal);
            tx.setPayerOpenid(openid);
            tx.setNotifyRawJson(decryptedJson);
            tx.setUpdatedAt(LocalDateTime.now());

            if (tx.getId() == null) transactionMapper.insert(tx);
            else transactionMapper.updateById(tx);

            if ("SUCCESS".equalsIgnoreCase(tradeState)) {
                BillingOrder o = billingOrderMapper.selectOne(new LambdaQueryWrapper<BillingOrder>()
                        .eq(BillingOrder::getOrderNo, outTradeNo));
                if (o != null && !"paid".equalsIgnoreCase(o.getStatus())) {
                    o.setStatus("paid");
                    o.setPaidAt(LocalDateTime.now());
                    billingOrderMapper.updateById(o);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("handle notify failed: " + e.getMessage(), e);
        }
    }
}

