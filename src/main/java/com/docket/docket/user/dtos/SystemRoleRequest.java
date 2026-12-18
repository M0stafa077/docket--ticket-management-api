package com.docket.docket.user.dtos;

import com.docket.docket.user.enums.SystemRole;

import jakarta.validation.constraints.NotNull;

public record SystemRoleRequest(@NotNull SystemRole systemRole) {
}
