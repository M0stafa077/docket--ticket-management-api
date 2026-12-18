package com.docket.docket.auth.dtos;

/** {@code expiresIn} is the access token lifetime in seconds. */
public record TokenResponse(String accessToken, String refreshToken, long expiresIn) {
}
