package com.zhiyiqianmian.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;

/**
 * 网关控制器 - 接入层
 * 提供网关管理接口
 */
@Slf4j
@RestController
@RequestMapping("/gateway")
public class GatewayController {

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RouteLocator routeLocator;

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "gateway-service");
        result.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(result);
    }

    /**
     * 获取所有注册的服务
     */
    @GetMapping("/services")
    public ResponseEntity<Map<String, Object>> getServices() {
        Map<String, Object> result = new HashMap<>();
        result.put("services", discoveryClient.getServices());
        result.put("count", discoveryClient.getServices().size());
        return ResponseEntity.ok(result);
    }

    /**
     * 获取服务详情
     */
    @GetMapping("/services/{serviceId}")
    public ResponseEntity<?> getServiceInstances(String serviceId) {
        return ResponseEntity.ok(discoveryClient.getInstances(serviceId));
    }

    /**
     * 获取所有路由配置
     */
    @GetMapping("/routes")
    public ResponseEntity<Flux<Route>> getRoutes() {
        return ResponseEntity.ok(routeLocator.getRoutes());
    }
}
