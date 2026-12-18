package com.docket.docket.tenant.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.tenant.dtos.AdminTenantDto;
import com.docket.docket.tenant.dtos.TenantDto;
import com.docket.docket.tenant.dtos.TenantMemberDto;
import com.docket.docket.tenant.services.TenantMemberService;
import com.docket.docket.tenant.services.TenantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminTenantController {

    private final TenantService tenantService;
    private final TenantMemberService memberService;

    @GetMapping("/users/{userId}/tenants")
    ApiResponse<PageDto<TenantDto>> listForUser(@PathVariable UUID userId, @Valid PageQuery page) {
        return ApiResponse.ok(tenantService.listForUser(userId, page));
    }

    @GetMapping("/tenants")
    ApiResponse<PageDto<AdminTenantDto>> list(@Valid PageQuery page) {
        return ApiResponse.ok(tenantService.listAll(page));
    }

    @GetMapping("/tenants/{tenantId}/members")
    ApiResponse<PageDto<TenantMemberDto>> listMembers(@PathVariable UUID tenantId, @Valid PageQuery page) {
        return ApiResponse.ok(memberService.listForAdmin(tenantId, page));
    }
}
