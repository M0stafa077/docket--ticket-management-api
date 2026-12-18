package com.docket.docket.auth.services;

import java.util.Optional;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.auth.dtos.LoginRequest;
import com.docket.docket.auth.dtos.RegisterRequest;
import com.docket.docket.auth.dtos.TokenResponse;
import com.docket.docket.auth.exceptions.EmailAlreadyRegisteredException;
import com.docket.docket.auth.exceptions.InvalidCredentialsException;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String dummyHash;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        User user = User.register(
            request.firstName(),
            request.lastName(),
            request.email(),
            passwordEncoder.encode(request.password()));
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            if (
                e.getCause() instanceof ConstraintViolationException violation
                    && violation.getKind() == ConstraintKind.UNIQUE
                ) {
                throw new EmailAlreadyRegisteredException();
            }

            throw e;
        }
        return tokenService.issue(user);
    }

    public TokenResponse login(LoginRequest request) {
        Optional<User> user = users.findByEmail(User.normalizeEmail(request.email()))
            .filter(u -> u.getPasswordHash() != null);

        String hash = user.map(User::getPasswordHash).orElse(dummyHash);
        boolean matches = passwordEncoder.matches(request.password(), hash);

        if (user.isEmpty() || !matches) {
            throw new InvalidCredentialsException();
        }
        return tokenService.issue(user.get());
    }
}
