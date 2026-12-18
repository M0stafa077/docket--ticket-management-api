package com.docket.docket.auth;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import com.docket.docket.common.api.ApiError;
import com.docket.docket.common.api.ApiErrorWriter;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] PUBLIC_PATHS = {"/auth/register", "/auth/login", "/auth/refresh", "/auth/logout"};

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationConverter converter,
            ApiErrorWriter errorWriter) throws Exception {
        AuthenticationEntryPoint entryPoint = authenticationEntryPoint(errorWriter);
        AccessDeniedHandler accessDeniedHandler = accessDeniedHandler(errorWriter);
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.POST, PUBLIC_PATHS).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e
                .authenticationEntryPoint(entryPoint)
                .accessDeniedHandler(accessDeniedHandler))
            .oauth2ResourceServer(o -> o
                .bearerTokenResolver(bearerTokenResolver())
                .jwt(j -> j.jwtAuthenticationConverter(converter))
                .authenticationEntryPoint(entryPoint)
                .accessDeniedHandler(accessDeniedHandler))
            .build();
    }

    private static AuthenticationEntryPoint authenticationEntryPoint(ApiErrorWriter errorWriter) {
        var bearer = new BearerTokenAuthenticationEntryPoint();
        return (request, response, exception) -> {
            bearer.commence(request, response, exception);
            errorWriter.write(response, HttpStatus.UNAUTHORIZED,
                ApiError.of("authentication_required", "Authentication required"));
        };
    }

    private static AccessDeniedHandler accessDeniedHandler(ApiErrorWriter errorWriter) {
        var bearer = new BearerTokenAccessDeniedHandler();
        return (request, response, exception) -> {
            bearer.handle(request, response, exception);
            errorWriter.write(response, HttpStatus.FORBIDDEN, ApiError.of("access_denied", "Access denied"));
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private static BearerTokenResolver bearerTokenResolver() {
        var defaultResolver = new DefaultBearerTokenResolver();
        var builder = PathPatternRequestMatcher.withDefaults();
        var publicPaths = new OrRequestMatcher(Arrays.stream(PUBLIC_PATHS)
            .<RequestMatcher>map(path -> builder.matcher(HttpMethod.POST, path))
            .toList());
        return request -> publicPaths.matches(request) ? null : defaultResolver.resolve(request);
    }
}
