package com.docket.docket.auth.dtos;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank @Size(max = 255) @Pattern(regexp = NO_CONTROL_CHARS) String firstName,
    @NotBlank @Size(max = 255) @Pattern(regexp = NO_CONTROL_CHARS) String lastName,
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 8) String password
) {

    private static final String NO_CONTROL_CHARS = "\\P{Cntrl}*";
    private static final int BCRYPT_MAX_BYTES = 72;

    @AssertTrue(message = "password must be at most 72 bytes")
    boolean isPasswordWithinBcryptLimit() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
    }
}
