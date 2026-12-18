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
import com.docket.docket.tenant.services.TenantService;
import com.docket.docket.tenant.dtos.TenantDto;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminTenantController {

    private final TenantService tenantService;

    @GetMapping("/users/{userId}/tenants")
    ApiResponse<PageDto<TenantDto>> listForUser(@PathVariable UUID userId, @Valid PageQuery page) {
        return ApiResponse.ok(tenantService.listForUser(userId, page));
    }
}
