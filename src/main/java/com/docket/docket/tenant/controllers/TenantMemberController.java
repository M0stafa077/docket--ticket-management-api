package com.docket.docket.tenant.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.RoleChangeRequest;
import com.docket.docket.tenant.dtos.TenantMemberDto;
import com.docket.docket.tenant.services.TenantMemberService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tenants/{tenantId}/members")
@RequiredArgsConstructor
public class TenantMemberController {

    private final TenantMemberService memberService;

    @GetMapping
    ApiResponse<PageDto<TenantMemberDto>> list(
        @PathVariable UUID tenantId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.list(tenantId, page, user));
    }

    @PatchMapping("/{userId}")
    ApiResponse<TenantMemberDto> changeRole(
        @PathVariable UUID tenantId,
        @PathVariable UUID userId,
        @Valid @RequestBody RoleChangeRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.changeRole(tenantId, userId, request.role(), user));
    }
}
