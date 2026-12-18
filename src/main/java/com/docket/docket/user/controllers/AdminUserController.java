package com.docket.docket.user.controllers;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.api.PageDto;
import com.docket.docket.common.api.PageQuery;
import com.docket.docket.user.dtos.UserDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository users;

    @GetMapping
    ApiResponse<PageDto<UserDto>> list(@Valid PageQuery page) {
        return ApiResponse.ok(PageDto.of(users.findAll(page.toPageable(Sort.by("createdAt"))).map(User::toDto)));
    }
}
