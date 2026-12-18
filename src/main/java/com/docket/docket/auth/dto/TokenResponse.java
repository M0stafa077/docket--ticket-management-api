package com.docket.docket.auth.dto;

/** {@code expiresIn} is the access token lifetime in seconds. */
public record TokenResponse(String accessToken, String refreshToken, long expiresIn) {
}
