package com.docket.docket.common.api;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserIdsRequest(@NotEmpty @Size(max = 100) List<@NotNull UUID> userIds) {
}
