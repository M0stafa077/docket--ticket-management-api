package com.docket.docket.workspace.dtos;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record TransferOwnershipRequest(@NotNull UUID userId) {
}
