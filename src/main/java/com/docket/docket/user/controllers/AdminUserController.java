package com.docket.docket.user.controllers;

import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.user.dtos.SystemRoleRequest;
import com.docket.docket.user.dtos.UserDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;
import com.docket.docket.user.services.SystemRoleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository users;
    private final SystemRoleService systemRoleService;

    @GetMapping
    ApiResponse<PageDto<UserDto>> list(@Valid PageQuery page) {
        return ApiResponse.ok(PageDto.of(users.findAll(page.toPageable(Sort.by("createdAt"))).map(User::toDto)));
    }

    @PatchMapping("/{userId}/system-role")
    ApiResponse<UserDto> changeSystemRole(
        @PathVariable UUID userId,
        @Valid @RequestBody SystemRoleRequest request,
        @CurrentUser User user
    ) {
        return ApiResponse.ok(systemRoleService.change(userId, request.systemRole(), user));
    }
}
