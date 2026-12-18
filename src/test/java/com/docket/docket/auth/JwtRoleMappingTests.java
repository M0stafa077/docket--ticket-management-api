package com.docket.docket.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import com.docket.docket.support.IntegrationTest;

@IntegrationTest
class JwtRoleMappingTests {

    @Autowired
    private JwtAuthenticationConverter converter;

    @Test
    void roleClaimBecomesRoleAuthority() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "HS256").subject("id").claim("role", "ADMIN").build();

        assertThat(converter.convert(jwt).getAuthorities())
            .extracting(GrantedAuthority::getAuthority)
            .contains("ROLE_ADMIN");
    }
}
