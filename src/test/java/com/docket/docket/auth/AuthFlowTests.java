package com.docket.docket.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.docket.docket.support.IntegrationTest;
import com.jayway.jsonpath.JsonPath;

@IntegrationTest
class AuthFlowTests {

    private static final String PASSWORD = "correct horse battery";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private final String email = "user-" + UUID.randomUUID() + "@example.com";

    private record Tokens(String access, String refresh) {
    }

    // --- register ---

    @Test
    void registerReturnsTokensThatOpenProtectedEndpoint() throws Exception {
        Tokens tokens = register(email);

        me(tokens.access())
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.email").value(email))
            .andExpect(jsonPath("$.data.systemRole").value("USER"))
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    void registerIgnoresRoleSentByClient() throws Exception {
        postJson("/auth/register", """
            {"firstName":"A","lastName":"B","email":"%s","password":"%s","systemRole":"ADMIN","role":"ADMIN"}
            """.formatted(email, PASSWORD));

        assertThat(jdbc.queryForObject("select system_role from users where email = ?", String.class, email))
            .isEqualTo("USER");
    }

    @Test
    void registerStoresPasswordHashed() throws Exception {
        register(email);

        assertThat(jdbc.queryForObject("select password_hash from users where email = ?", String.class, email))
            .startsWith("{bcrypt}");
    }

    @Test
    void registerRejectsDuplicateEmailIgnoringCase() throws Exception {
        register(email);

        postJson("/auth/register", registerBody(email.toUpperCase(), PASSWORD)).andExpect(status().isConflict());
    }

    @Test
    void registerRejectsInvalidEmail() throws Exception {
        postJson("/auth/register", registerBody("not-an-email", PASSWORD)).andExpect(status().isBadRequest());
    }

    @Test
    void registerRejectsShortPassword() throws Exception {
        postJson("/auth/register", registerBody(email, "short")).andExpect(status().isBadRequest());
    }

    @Test
    void registerRejectsPasswordOverBcryptByteLimit() throws Exception {
        // 40 characters, but 80 bytes in UTF-8. BCrypt accepts at most 72 bytes.
        postJson("/auth/register", registerBody(email, "é".repeat(40))).andExpect(status().isBadRequest());
    }

    @Test
    void registerRejectsControlCharactersInName() throws Exception {
        postJson("/auth/register", """
            {"firstName":"a\\u0000b","lastName":"B","email":"%s","password":"%s"}
            """.formatted(email, PASSWORD)).andExpect(status().isBadRequest());
    }

    // --- login ---

    @Test
    void loginIgnoresEmailCase() throws Exception {
        register(email);

        login(email.toUpperCase(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void loginFailureDoesNotRevealWhetherEmailExists() throws Exception {
        register(email);

        String wrongPassword = login(email, "wrong password").andExpect(status().isUnauthorized())
            .andReturn().getResponse().getContentAsString();
        String unknownEmail = login("nobody-" + email, PASSWORD).andExpect(status().isUnauthorized())
            .andReturn().getResponse().getContentAsString();

        assertThat(wrongPassword).isNotEmpty().isEqualTo(unknownEmail);
    }

    @Test
    void loginRejectsUserWithoutPassword() throws Exception {
        register(email);
        jdbc.update("update users set password_hash = null where email = ?", email);

        login(email, PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void loginRejectsPasswordOverBcryptByteLimit() throws Exception {
        register(email);

        login(email, "é".repeat(40)).andExpect(status().isUnauthorized());
    }

    @Test
    void loginRejectsMalformedEmail() throws Exception {
        // Postgres refuses NUL characters, so this must stop at validation.
        login("a\\u0000b", PASSWORD).andExpect(status().isBadRequest());
    }

    // --- access token ---

    @Test
    void protectedEndpointRejectsMissingToken() throws Exception {
        mvc.perform(get("/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsTokenSignedWithOtherKey() throws Exception {
        register(email);
        SecretKey otherKey = new SecretKeySpec(new byte[32], "HmacSHA256");

        me(signToken(otherKey, Instant.now())).andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsExpiredToken() throws Exception {
        register(email);

        me(expiredAccessToken()).andExpect(status().isUnauthorized());
        // Same key, not expired: proves the rejection above is about expiry.
        me(signToken(appKey(), Instant.now())).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointRejectsTokenOfDeletedUser() throws Exception {
        Tokens tokens = register(email);
        jdbc.update("delete from users where email = ?", email);

        me(tokens.access()).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshTokenIsNotAcceptedAsAccessToken() throws Exception {
        me(register(email).refresh()).andExpect(status().isUnauthorized());
    }

    // --- refresh ---

    @Test
    void refreshReturnsNewWorkingPair() throws Exception {
        Tokens first = register(email);

        Tokens second = tokens(refresh(first.refresh()).andExpect(status().isOk()));

        assertThat(second.refresh()).isNotEqualTo(first.refresh());
        me(second.access()).andExpect(status().isOk());
        refresh(second.refresh()).andExpect(status().isOk());
    }

    @Test
    void reusedRefreshTokenRevokesAllSessionsOfUser() throws Exception {
        Tokens stolen = register(email);
        Tokens rotated = tokens(refresh(stolen.refresh()));
        Tokens otherDevice = tokens(login(email, PASSWORD));

        refresh(stolen.refresh()).andExpect(status().isUnauthorized());

        refresh(rotated.refresh()).andExpect(status().isUnauthorized());
        refresh(otherDevice.refresh()).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRejectsExpiredToken() throws Exception {
        Tokens tokens = register(email);
        jdbc.update("""
            update refresh_tokens set expires_at = now() - interval '1 minute'
            where user_id = (select id from users where email = ?)
            """, email);

        refresh(tokens.refresh()).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRejectsUnknownToken() throws Exception {
        refresh("no-such-token").andExpect(status().isUnauthorized());
    }

    @Test
    void refreshWorksWhenClientStillSendsExpiredAccessToken() throws Exception {
        Tokens tokens = register(email);

        mvc.perform(post("/auth/refresh")
                .header("Authorization", "Bearer " + expiredAccessToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content(refreshBody(tokens.refresh())))
            .andExpect(status().isOk());
    }

    @Test
    void refreshTokenIsNotStoredInPlainText() throws Exception {
        Tokens tokens = register(email);

        assertThat(jdbc.queryForObject("select count(*) from refresh_tokens where token_hash = ?", Integer.class,
            tokens.refresh())).isZero();
    }

    // --- logout ---

    @Test
    void logoutRevokesOnlyThatRefreshToken() throws Exception {
        Tokens thisDevice = register(email);
        Tokens otherDevice = tokens(login(email, PASSWORD));

        postJson("/auth/logout", refreshBody(thisDevice.refresh())).andExpect(status().isNoContent());

        refresh(otherDevice.refresh()).andExpect(status().isOk());
        refresh(thisDevice.refresh()).andExpect(status().isUnauthorized());
    }

    // --- helpers ---

    private Tokens register(String email) throws Exception {
        return tokens(postJson("/auth/register", registerBody(email, PASSWORD)).andExpect(status().isCreated()));
    }

    private ResultActions login(String email, String password) throws Exception {
        return postJson("/auth/login", """
            {"email":"%s","password":"%s"}""".formatted(email, password));
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return postJson("/auth/refresh", refreshBody(refreshToken));
    }

    private ResultActions me(String accessToken) throws Exception {
        return mvc.perform(get("/me").header("Authorization", "Bearer " + accessToken));
    }

    private ResultActions postJson(String path, String body) throws Exception {
        return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static Tokens tokens(ResultActions result) throws Exception {
        String json = result.andReturn().getResponse().getContentAsString();
        return new Tokens(JsonPath.read(json, "$.data.accessToken"), JsonPath.read(json, "$.data.refreshToken"));
    }

    private static String registerBody(String email, String password) {
        return """
            {"firstName":"Test","lastName":"User","email":"%s","password":"%s"}""".formatted(email, password);
    }

    private static String refreshBody(String refreshToken) {
        return """
            {"refreshToken":"%s"}""".formatted(refreshToken);
    }

    private String expiredAccessToken() {
        // One hour back: the decoder allows 60 seconds of clock skew.
        return signToken(appKey(), Instant.now().minus(Duration.ofHours(1)));
    }

    /** Signs a token for the registered user, valid for 5 minutes from issuedAt. */
    private String signToken(SecretKey key, Instant issuedAt) {
        UUID userId = jdbc.queryForObject("select id from users where email = ?", UUID.class, email);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(userId.toString())
            .claim("role", "USER")
            .issuedAt(issuedAt)
            .expiresAt(issuedAt.plus(Duration.ofMinutes(5)))
            .build();
        return NimbusJwtEncoder.withSecretKey(key).build().encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private static SecretKey appKey() {
        return new SecretKeySpec(Base64.getDecoder().decode(IntegrationTest.JWT_SECRET), "HmacSHA256");
    }
}
