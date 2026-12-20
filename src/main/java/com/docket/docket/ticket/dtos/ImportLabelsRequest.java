package com.docket.docket.ticket.dtos;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ImportLabelsRequest(@NotNull UUID sourceProjectId) {
}
