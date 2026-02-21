package com.zhiyiqianmian.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.auth.dto.*;
import com.zhiyiqianmian.auth.entity.ValueAddedDelivery;
import com.zhiyiqianmian.auth.entity.ValueAddedOrder;
import com.zhiyiqianmian.auth.entity.ValueAddedService;
import com.zhiyiqianmian.auth.mapper.ValueAddedDeliveryMapper;
import com.zhiyiqianmian.auth.mapper.ValueAddedOrderMapper;
import com.zhiyiqianmian.auth.mapper.ValueAddedServiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 增值服务模块 - 核心服务层（4.2 MVP：商品目录 + 下单 + 交付记录）
 *
 * 说明：支付在此版本中用“模拟已支付”来驱动交付，后续可接入真实支付网关。
 */
@Service
@RequiredArgsConstructor
public class ValueAddedModuleService {

    private final ValueAddedServiceMapper serviceMapper;
    private final ValueAddedOrderMapper orderMapper;
    private final ValueAddedDeliveryMapper deliveryMapper;

    public List<ValueAddedServiceResponse> listServices() {
        List<ValueAddedService> list = serviceMapper.selectList(new LambdaQueryWrapper<ValueAddedService>()
                .eq(ValueAddedService::getStatus, 1)
                .orderByAsc(ValueAddedService::getId));
        return list.stream().map(this::toServiceResp).collect(Collectors.toList());
    }

    @Transactional
    public ValueAddedOrderResponse createOrder(ValueAddedOrderCreateRequest req) {
        if (req == null || req.getUserId() == null) throw new RuntimeException("userId is required");
        if (!StringUtils.hasText(req.getServiceCode())) throw new RuntimeException("serviceCode is required");

        ValueAddedService svc = serviceMapper.selectOne(new LambdaQueryWrapper<ValueAddedService>()
                .eq(ValueAddedService::getServiceCode, req.getServiceCode())
                .eq(ValueAddedService::getStatus, 1));
        if (svc == null) throw new RuntimeException("service not available");

        int qty = (req.getQuantity() == null || req.getQuantity() <= 0) ? 1 : req.getQuantity();
        long amount = (svc.getPriceCents() == null ? 0 : svc.getPriceCents()) * (long) qty;

        String orderNo = "VA" + System.currentTimeMillis() + UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        ValueAddedOrder o = new ValueAddedOrder();
        o.setOrderNo(orderNo);
        o.setUserId(req.getUserId());
        o.setBrandId(req.getBrandId());
        o.setServiceCode(req.getServiceCode());
        o.setQuantity(qty);
        o.setAmountCents(amount);
        o.setCurrency(svc.getCurrency());
        o.setStatus("paid"); // MVP：直接视为已支付
        o.setRequestPayloadJson(req.getRequestPayloadJson());
        o.setPaidAt(LocalDateTime.now());
        o.setCreatedAt(LocalDateTime.now());
        o.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(o);

        // 创建交付记录（MVP：立即完成一个“占位交付结果”）
        ValueAddedDelivery d = new ValueAddedDelivery();
        d.setOrderNo(orderNo);
        d.setStatus("success");
        d.setStartedAt(LocalDateTime.now());
        d.setFinishedAt(LocalDateTime.now());
        d.setResultPayloadJson(buildPlaceholderResult(o));
        d.setCreatedAt(LocalDateTime.now());
        deliveryMapper.insert(d);

        return toOrderResp(o);
    }

    public ValueAddedOrderResponse getOrder(String orderNo) {
        ValueAddedOrder o = orderMapper.selectOne(new LambdaQueryWrapper<ValueAddedOrder>()
                .eq(ValueAddedOrder::getOrderNo, orderNo));
        if (o == null) return null;
        return toOrderResp(o);
    }

    public ValueAddedDeliveryResponse getLatestDelivery(String orderNo) {
        List<ValueAddedDelivery> list = deliveryMapper.selectList(new LambdaQueryWrapper<ValueAddedDelivery>()
                .eq(ValueAddedDelivery::getOrderNo, orderNo)
                .orderByDesc(ValueAddedDelivery::getId)
                .last("LIMIT 1"));
        if (list == null || list.isEmpty()) return null;
        return toDeliveryResp(list.get(0));
    }

    private String buildPlaceholderResult(ValueAddedOrder o) {
        // MVP：用 resultPayloadJson 统一输出交付结果，后续可由不同策略写入真实结果
        String code = o.getServiceCode();
        if ("trademark_screening".equals(code)) {
            return "{\"type\":\"trademark_screening\",\"status\":\"success\",\"note\":\"已创建商标初筛交付（MVP占位）。建议对接 translation-service 的 /trademark/search 输出真实命中结果\"}";
        }
        if ("industry_pack".equals(code)) {
            return "{\"type\":\"industry_pack\",\"status\":\"success\",\"note\":\"已创建行业包开通交付（MVP占位）。后续可写入 entitlement 开通结果\"}";
        }
        if ("insight_report".equals(code)) {
            return "{\"type\":\"insight_report\",\"status\":\"success\",\"note\":\"已创建洞察报告交付（MVP占位）。后续可由 data-service 生成报告并提供下载链接\"}";
        }
        return "{\"type\":\"unknown\",\"status\":\"success\"}";
    }

    private ValueAddedServiceResponse toServiceResp(ValueAddedService s) {
        ValueAddedServiceResponse r = new ValueAddedServiceResponse();
        r.setServiceCode(s.getServiceCode());
        r.setServiceName(s.getServiceName());
        r.setServiceType(s.getServiceType());
        r.setPriceCents(s.getPriceCents());
        r.setCurrency(s.getCurrency());
        r.setDescription(s.getDescription());
        r.setDeliverSlaHours(s.getDeliverSlaHours());
        r.setStatus(s.getStatus());
        r.setConfigJson(s.getConfigJson());
        return r;
    }

    private ValueAddedOrderResponse toOrderResp(ValueAddedOrder o) {
        ValueAddedOrderResponse r = new ValueAddedOrderResponse();
        r.setOrderNo(o.getOrderNo());
        r.setUserId(o.getUserId());
        r.setBrandId(o.getBrandId());
        r.setServiceCode(o.getServiceCode());
        r.setQuantity(o.getQuantity());
        r.setAmountCents(o.getAmountCents());
        r.setCurrency(o.getCurrency());
        r.setStatus(o.getStatus());
        r.setCreatedAt(o.getCreatedAt());
        r.setPaidAt(o.getPaidAt());
        return r;
    }

    private ValueAddedDeliveryResponse toDeliveryResp(ValueAddedDelivery d) {
        ValueAddedDeliveryResponse r = new ValueAddedDeliveryResponse();
        r.setOrderNo(d.getOrderNo());
        r.setStatus(d.getStatus());
        r.setResultPayloadJson(d.getResultPayloadJson());
        r.setErrorMessage(d.getErrorMessage());
        r.setStartedAt(d.getStartedAt());
        r.setFinishedAt(d.getFinishedAt());
        return r;
    }
}

