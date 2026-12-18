package com.docket.docket.user.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.user.dtos.UserDto;
import com.docket.docket.user.entities.User;

@RestController
public class UserController {

    @GetMapping("/me")
    ApiResponse<UserDto> me(@CurrentUser User user) {
        return ApiResponse.ok(user.toDto());
    }
}
