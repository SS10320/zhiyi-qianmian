package com.zhiyiqianmian.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhiyiqianmian.auth.dto.*;
import com.zhiyiqianmian.auth.entity.*;
import com.zhiyiqianmian.auth.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 多账号协同：组织/成员/角色（MVP）
 *
 * 注意：这里不做邮件发送，仅生成 inviteToken；实际可接入邮件/短信/企业微信。
 */
@Service
@RequiredArgsConstructor
public class OrgCollaborationService {

    private final OrgMapper orgMapper;
    private final OrgMemberMapper memberMapper;
    private final RbacRoleMapper roleMapper;
    private final RbacMemberRoleMapper memberRoleMapper;

    @Transactional
    public Org createOrg(OrgCreateRequest req) {
        if (req == null || req.getOwnerUserId() == null) throw new RuntimeException("ownerUserId is required");
        if (!StringUtils.hasText(req.getOrgName())) throw new RuntimeException("orgName is required");

        Org o = new Org();
        o.setOrgName(req.getOrgName());
        o.setOwnerUserId(req.getOwnerUserId());
        o.setStatus(1);
        o.setCreatedAt(LocalDateTime.now());
        o.setUpdatedAt(LocalDateTime.now());
        orgMapper.insert(o);

        // owner 成员
        OrgMember m = new OrgMember();
        m.setOrgId(o.getId());
        m.setUserId(req.getOwnerUserId());
        m.setMemberStatus("active");
        m.setCreatedAt(LocalDateTime.now());
        m.setUpdatedAt(LocalDateTime.now());
        memberMapper.insert(m);

        // 初始化角色（owner/admin/member/viewer）
        ensureDefaultRoles(o.getId());

        // 绑定 owner 角色
        RbacRole ownerRole = roleMapper.selectOne(new LambdaQueryWrapper<RbacRole>()
                .eq(RbacRole::getOrgId, o.getId())
                .eq(RbacRole::getRoleCode, "owner"));
        if (ownerRole != null) {
            RbacMemberRole mr = new RbacMemberRole();
            mr.setOrgId(o.getId());
            mr.setUserId(req.getOwnerUserId());
            mr.setRoleId(ownerRole.getId());
            memberRoleMapper.insert(mr);
        }

        return o;
    }

    @Transactional
    public OrgInviteResponse invite(OrgInviteRequest req) {
        if (req == null || req.getOrgId() == null) throw new RuntimeException("orgId is required");
        if (req.getInviterUserId() == null) throw new RuntimeException("inviterUserId is required");
        if (!StringUtils.hasText(req.getInviteEmail())) throw new RuntimeException("inviteEmail is required");

        // MVP：不做权限校验，后续在 RBAC 完善后校验 inviter 是否有 member.invite

        String token = UUID.randomUUID().toString().replace("-", "");
        OrgMember m = new OrgMember();
        m.setOrgId(req.getOrgId());
        m.setUserId(0L); // 邀请阶段用户未知
        m.setMemberStatus("invited");
        m.setInviteEmail(req.getInviteEmail());
        m.setInviteToken(token);
        m.setCreatedAt(LocalDateTime.now());
        m.setUpdatedAt(LocalDateTime.now());
        memberMapper.insert(m);

        OrgInviteResponse r = new OrgInviteResponse();
        r.setOrgId(req.getOrgId());
        r.setInviteEmail(req.getInviteEmail());
        r.setInviteToken(token);
        r.setStatus("invited");
        return r;
    }

    @Transactional
    public OrgMember join(OrgJoinRequest req) {
        if (req == null) throw new RuntimeException("request is required");
        if (!StringUtils.hasText(req.getInviteToken())) throw new RuntimeException("inviteToken is required");
        if (req.getUserId() == null) throw new RuntimeException("userId is required");

        OrgMember invite = memberMapper.selectOne(new LambdaQueryWrapper<OrgMember>()
                .eq(OrgMember::getInviteToken, req.getInviteToken())
                .eq(OrgMember::getMemberStatus, "invited"));
        if (invite == null) throw new RuntimeException("invalid invite token");

        // 将邀请记录转为真实成员（简化：复用同一行记录）
        invite.setUserId(req.getUserId());
        invite.setMemberStatus("active");
        invite.setInviteToken(null);
        invite.setUpdatedAt(LocalDateTime.now());
        memberMapper.updateById(invite);

        ensureDefaultRoles(invite.getOrgId());

        // 默认赋予 member 角色
        RbacRole memberRole = roleMapper.selectOne(new LambdaQueryWrapper<RbacRole>()
                .eq(RbacRole::getOrgId, invite.getOrgId())
                .eq(RbacRole::getRoleCode, "member"));
        if (memberRole != null) {
            RbacMemberRole mr = new RbacMemberRole();
            mr.setOrgId(invite.getOrgId());
            mr.setUserId(req.getUserId());
            mr.setRoleId(memberRole.getId());
            memberRoleMapper.insert(mr);
        }

        return invite;
    }

    public List<OrgMemberResponse> listMembers(Long orgId) {
        List<OrgMember> members = memberMapper.selectList(new LambdaQueryWrapper<OrgMember>()
                .eq(OrgMember::getOrgId, orgId)
                .eq(OrgMember::getMemberStatus, "active"));
        if (members == null) return List.of();

        // roleId -> roleCode
        Map<Long, String> roleId2Code = roleMapper.selectList(new LambdaQueryWrapper<RbacRole>()
                        .eq(RbacRole::getOrgId, orgId))
                .stream().collect(Collectors.toMap(RbacRole::getId, RbacRole::getRoleCode, (a, b) -> a));

        List<RbacMemberRole> mrs = memberRoleMapper.selectList(new LambdaQueryWrapper<RbacMemberRole>()
                .eq(RbacMemberRole::getOrgId, orgId));
        Map<Long, List<String>> userRoles = new HashMap<>();
        for (RbacMemberRole mr : mrs) {
            userRoles.computeIfAbsent(mr.getUserId(), k -> new ArrayList<>())
                    .add(roleId2Code.getOrDefault(mr.getRoleId(), "unknown"));
        }

        return members.stream().map(m -> {
            OrgMemberResponse r = new OrgMemberResponse();
            r.setOrgId(m.getOrgId());
            r.setUserId(m.getUserId());
            r.setMemberStatus(m.getMemberStatus());
            List<String> roles = userRoles.getOrDefault(m.getUserId(), List.of());
            r.setRoles(String.join(",", roles));
            return r;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void assignRole(RoleAssignRequest req) {
        if (req == null) throw new RuntimeException("request is required");
        if (req.getOrgId() == null) throw new RuntimeException("orgId is required");
        if (req.getOperatorUserId() == null) throw new RuntimeException("operatorUserId is required");
        if (req.getTargetUserId() == null) throw new RuntimeException("targetUserId is required");
        if (!StringUtils.hasText(req.getRoleCode())) throw new RuntimeException("roleCode is required");

        RbacRole role = roleMapper.selectOne(new LambdaQueryWrapper<RbacRole>()
                .eq(RbacRole::getOrgId, req.getOrgId())
                .eq(RbacRole::getRoleCode, req.getRoleCode()));
        if (role == null) throw new RuntimeException("role not found");

        // 简化：若已存在则忽略
        RbacMemberRole existing = memberRoleMapper.selectOne(new LambdaQueryWrapper<RbacMemberRole>()
                .eq(RbacMemberRole::getOrgId, req.getOrgId())
                .eq(RbacMemberRole::getUserId, req.getTargetUserId())
                .eq(RbacMemberRole::getRoleId, role.getId()));
        if (existing != null) return;

        RbacMemberRole mr = new RbacMemberRole();
        mr.setOrgId(req.getOrgId());
        mr.setUserId(req.getTargetUserId());
        mr.setRoleId(role.getId());
        memberRoleMapper.insert(mr);
    }

    private void ensureDefaultRoles(Long orgId) {
        List<String> codes = List.of("owner", "admin", "member", "viewer");
        for (String c : codes) {
            RbacRole r = roleMapper.selectOne(new LambdaQueryWrapper<RbacRole>()
                    .eq(RbacRole::getOrgId, orgId)
                    .eq(RbacRole::getRoleCode, c));
            if (r != null) continue;
            RbacRole nr = new RbacRole();
            nr.setOrgId(orgId);
            nr.setRoleCode(c);
            nr.setRoleName(c.toUpperCase());
            nr.setCreatedAt(LocalDateTime.now());
            roleMapper.insert(nr);
        }
    }
}

