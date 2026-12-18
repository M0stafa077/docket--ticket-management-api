package com.docket.docket.project.dtos;

import java.util.UUID;

public record ProjectMemberDto(UUID id, String firstName, String lastName, String email, boolean direct) {
}
