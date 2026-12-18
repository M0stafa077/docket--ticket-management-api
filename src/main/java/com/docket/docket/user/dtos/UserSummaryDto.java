package com.docket.docket.user.dtos;

import java.util.UUID;

public record UserSummaryDto(UUID id, String firstName, String lastName, String email) {
}
