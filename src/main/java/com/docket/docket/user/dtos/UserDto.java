package com.docket.docket.user.dtos;

import java.util.UUID;

import com.docket.docket.plan.enums.Plan;
import com.docket.docket.user.enums.SystemRole;

public record UserDto(
    UUID id,
    String firstName,
    String lastName,
    String email,
    SystemRole systemRole,
    Plan plan
) {
}
