package com.docket.docket.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;

@RestController
public class UserController {

    @GetMapping("/me")
    ApiResponse<UserResponse> me(@CurrentUser User user) {
        return ApiResponse.ok(UserResponse.from(user));
    }
}
