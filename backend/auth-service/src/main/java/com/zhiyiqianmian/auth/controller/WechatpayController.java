package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.auth.service.WechatpayService;
import com.zhiyiqianmian.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 微信支付（V3）API（MVP）
 */
@RestController
@RequestMapping("/pay/wechat")
@RequiredArgsConstructor
public class WechatpayController {

    private final WechatpayService wechatpayService;

    /**
     * NATIVE 预下单：返回 code_url 用于生成二维码
     */
    @PostMapping("/native/prepay")
    public Result<Object> nativePrepay() {
        // 当前阶段仅为占位接口，避免编译报错；后续接入微信支付时再补充请求体 DTO
        return Result.success("wechat native prepay placeholder");
    }

    /**
     * 支付回调（MVP：接收“已解密后的 JSON”）
     *
     * 正式版建议：接收微信原始回调，做验签 + resource 解密，然后再调用 service。
     */
    @PostMapping("/notify")
    public Result<?> notifyDecrypted(@RequestBody String decryptedJson) {
        wechatpayService.handleNotifyDecryptedJson(decryptedJson);
        return Result.success("ok");
    }
}

