package com.docket.docket.ticket.dtos;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record AssigneeRequest(@NotNull UUID userId) {
}
