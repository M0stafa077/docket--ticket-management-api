package com.docket.docket.user.controllers;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.user.dtos.UserDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository users;

    @GetMapping
    ApiResponse<List<UserDto>> list() {
        return ApiResponse.ok(users.findAll(Sort.by("createdAt")).stream()
            .map(User::toDto)
            .toList());
    }
}
