package com.docket.docket.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

/** Boots the full app against a throwaway Postgres container. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = "jwt.secret=" + IntegrationTest.JWT_SECRET)
@AutoConfigureMockMvc
@Import(PostgresTestConfig.class)
public @interface IntegrationTest {

    /** Base64 of 32 fixed bytes. Test-only. */
    String JWT_SECRET = "dGVzdC1vbmx5LXNlY3JldC0wMTIzNDU2Nzg5YWJjZGU=";
}
