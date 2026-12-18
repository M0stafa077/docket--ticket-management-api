package com.docket.docket.user;

import java.util.UUID;

import com.docket.docket.user.enums.SystemRole;

public record UserResponse(UUID id, String firstName, String lastName, String email, SystemRole systemRole) {

    static UserResponse from(User user) {
        return new UserResponse(
            user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getSystemRole());
    }
}
