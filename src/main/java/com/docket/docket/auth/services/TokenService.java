package com.docket.docket.auth.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.auth.JwtConfig;
import com.docket.docket.auth.JwtProperties;
import com.docket.docket.auth.dtos.TokenResponse;
import com.docket.docket.auth.entities.RefreshToken;
import com.docket.docket.auth.exceptions.InvalidRefreshTokenException;
import com.docket.docket.auth.repositories.RefreshTokenRepository;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final int REFRESH_TOKEN_BYTES = 32;

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;
    private final RefreshTokenRepository refreshTokens;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public TokenResponse issue(User user) {
        Instant now = Instant.now();
        return new TokenResponse(
            createAccessToken(user, now),
            createRefreshToken(user, now),
            properties.accessTokenTtl().toSeconds());
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public TokenResponse refresh(String rawToken) {
        Instant now = Instant.now();
        RefreshToken token = refreshTokens.findByTokenHash(hash(rawToken))
            .orElseThrow(InvalidRefreshTokenException::new);

        if (refreshTokens.revoke(token.getTokenHash(), now) == 0) {
            refreshTokens.revokeAllOfUser(token.getUser().getId(), now);
            throw new InvalidRefreshTokenException();
        }
        if (token.getExpiresAt().isBefore(now)) {
            throw new InvalidRefreshTokenException();
        }
        return issue(token.getUser());
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokens.revoke(hash(rawToken), Instant.now());
    }

    @Transactional
    public void revokeAllOf(UUID userId) {
        refreshTokens.revokeAllOfUser(userId, Instant.now());
    }

    private String createAccessToken(User user, Instant now) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(user.getId().toString())
            .claim(JwtConfig.ROLE_CLAIM, user.getSystemRole().name())
            .issuedAt(now)
            .expiresAt(now.plus(properties.accessTokenTtl()))
            .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String createRefreshToken(User user, Instant now) {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        random.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokens.save(new RefreshToken(user, hash(rawToken), now.plus(properties.refreshTokenTtl())));
        return rawToken;
    }

    private static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
