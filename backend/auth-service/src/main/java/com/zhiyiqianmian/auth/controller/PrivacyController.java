package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.auth.dto.ConsentUpsertRequest;
import com.zhiyiqianmian.auth.dto.DsarCreateRequest;
import com.zhiyiqianmian.auth.entity.DataSubjectRequest;
import com.zhiyiqianmian.auth.entity.PrivacyConsent;
import com.zhiyiqianmian.auth.service.PrivacyService;
import com.zhiyiqianmian.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 隐私合规 Controller（最小骨架）
 */
@Slf4j
@RestController
@RequestMapping("/privacy")
public class PrivacyController {

    @Autowired
    private PrivacyService privacyService;

    /**
     * 写入/更新同意记录（用于 EU/US 持久化等“额外”场景）
     */
    @PostMapping("/consent")
    public Result<PrivacyConsent> upsertConsent(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody ConsentUpsertRequest req,
            HttpServletRequest httpReq
    ) {
        Long userId = Long.parseLong(userIdStr);
        String ip = httpReq.getRemoteAddr();
        String ua = httpReq.getHeader("User-Agent");
        return Result.success(privacyService.upsertConsent(userId, req, ip, ua));
    }

    /**
     * 提交 DSAR 请求（export/delete/access/opt_out）
     */
    @PostMapping("/dsar")
    public Result<DataSubjectRequest> createDsar(
            @RequestHeader("X-User-Id") String userIdStr,
            @RequestBody DsarCreateRequest req
    ) {
        Long userId = Long.parseLong(userIdStr);
        return Result.success(privacyService.createDsar(userId, req));
    }

    /**
     * 查看 DSAR 列表
     */
    @GetMapping("/dsar")
    public Result<List<DataSubjectRequest>> listDsar(@RequestHeader("X-User-Id") String userIdStr) {
        Long userId = Long.parseLong(userIdStr);
        return Result.success(privacyService.listDsar(userId));
    }
}

