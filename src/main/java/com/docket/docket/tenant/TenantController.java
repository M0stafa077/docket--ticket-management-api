package com.docket.docket.tenant;

import java.util.List;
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
import com.docket.docket.tenant.dto.TenantDto;
import com.docket.docket.tenant.dto.TenantRequest;
import com.docket.docket.user.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ApiResponse<TenantDto> create(
        @Valid @RequestBody TenantRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(tenantService.create(request.name(), user));
    }

    @GetMapping
    ApiResponse<List<TenantDto>> list(@CurrentUser User user) {
        return ApiResponse.ok(tenantService.list(user));
    }

    @PatchMapping("/{id}")
    ApiResponse<TenantDto> rename(@PathVariable UUID id, @Valid @RequestBody TenantRequest request,
            @CurrentUser User user) {
        return ApiResponse.ok(tenantService.rename(id, request.name(), user));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id, @CurrentUser User user) {
        tenantService.delete(id, user);
    }
}
