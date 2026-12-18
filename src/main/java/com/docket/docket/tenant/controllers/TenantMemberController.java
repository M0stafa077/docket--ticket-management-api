package com.docket.docket.tenant.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.RoleChangeRequest;
import com.docket.docket.tenant.dtos.TenantDto;
import com.docket.docket.tenant.dtos.TenantMemberDto;
import com.docket.docket.tenant.dtos.TransferOwnershipRequest;
import com.docket.docket.tenant.services.TenantMemberService;
import com.docket.docket.user.entities.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tenants/{tenantId}")
@RequiredArgsConstructor
public class TenantMemberController {

    private final TenantMemberService memberService;

    @GetMapping("/members")
    ApiResponse<PageDto<TenantMemberDto>> list(
        @PathVariable UUID tenantId,
        @Valid PageQuery page,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.list(tenantId, page, user));
    }

    @PatchMapping("/members/{userId}")
    ApiResponse<TenantMemberDto> changeRole(
        @PathVariable UUID tenantId,
        @PathVariable UUID userId,
        @Valid @RequestBody RoleChangeRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.changeRole(tenantId, userId, request.role(), user));
    }

    @DeleteMapping("/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable UUID tenantId, @PathVariable UUID userId, @CurrentUser User user) {
        memberService.remove(tenantId, userId, user);
    }

    @PostMapping("/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@PathVariable UUID tenantId, @CurrentUser User user) {
        memberService.leave(tenantId, user);
    }

    @PostMapping("/ownership-transfer")
    ApiResponse<TenantDto> transferOwnership(
        @PathVariable UUID tenantId,
        @Valid @RequestBody TransferOwnershipRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(memberService.transferOwnership(tenantId, request.userId(), user));
    }
}
