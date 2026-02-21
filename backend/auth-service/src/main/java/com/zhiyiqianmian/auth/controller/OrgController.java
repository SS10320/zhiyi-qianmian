package com.zhiyiqianmian.auth.controller;

import com.zhiyiqianmian.auth.dto.*;
import com.zhiyiqianmian.auth.entity.Org;
import com.zhiyiqianmian.auth.entity.OrgMember;
import com.zhiyiqianmian.auth.service.OrgCollaborationService;
import com.zhiyiqianmian.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 组织/多账号协同 API（MVP）
 */
@RestController
@RequestMapping("/org")
@RequiredArgsConstructor
public class OrgController {

    private final OrgCollaborationService orgCollaborationService;

    @PostMapping("/create")
    public Result<Org> create(@RequestBody OrgCreateRequest req) {
        return Result.success(orgCollaborationService.createOrg(req));
    }

    @PostMapping("/invite")
    public Result<OrgInviteResponse> invite(@RequestBody OrgInviteRequest req) {
        return Result.success(orgCollaborationService.invite(req));
    }

    @PostMapping("/join")
    public Result<OrgMember> join(@RequestBody OrgJoinRequest req) {
        return Result.success(orgCollaborationService.join(req));
    }

    @GetMapping("/{orgId}/members")
    public Result<List<OrgMemberResponse>> members(@PathVariable Long orgId) {
        return Result.success(orgCollaborationService.listMembers(orgId));
    }

    @PostMapping("/role/assign")
    public Result<?> assign(@RequestBody RoleAssignRequest req) {
        orgCollaborationService.assignRole(req);
        return Result.success("ok");
    }
}

