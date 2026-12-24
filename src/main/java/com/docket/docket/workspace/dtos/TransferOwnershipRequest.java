package com.docket.docket.tenant.dtos;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record TransferOwnershipRequest(@NotNull UUID userId) {
}
