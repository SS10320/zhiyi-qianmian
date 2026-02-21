package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.auth.dto.*;
import com.zhiyiqianmian.auth.service.ValueAddedModuleService;
import com.zhiyiqianmian.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 增值服务模块 API - 接入层（4.2）
 */
@RestController
@RequestMapping("/va")
@RequiredArgsConstructor
public class ValueAddedController {

    private final ValueAddedModuleService valueAddedModuleService;

    @GetMapping("/services")
    public Result<List<ValueAddedServiceResponse>> listServices() {
        return Result.success(valueAddedModuleService.listServices());
    }

    @PostMapping("/orders")
    public Result<ValueAddedOrderResponse> createOrder(@RequestBody ValueAddedOrderCreateRequest req) {
        return Result.success(valueAddedModuleService.createOrder(req));
    }

    @GetMapping("/orders/{orderNo}")
    public Result<ValueAddedOrderResponse> getOrder(@PathVariable String orderNo) {
        return Result.success(valueAddedModuleService.getOrder(orderNo));
    }

    @GetMapping("/orders/{orderNo}/delivery")
    public Result<ValueAddedDeliveryResponse> getLatestDelivery(@PathVariable String orderNo) {
        return Result.success(valueAddedModuleService.getLatestDelivery(orderNo));
    }
}

