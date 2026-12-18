package com.docket.docket.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;

@RestController
public class UserController {

    @GetMapping("/me")
    UserResponse me(@CurrentUser User user) {
        return UserResponse.from(user);
    }
}
