package com.docket.docket.user.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.docket.docket.auth.services.TokenService;
import com.docket.docket.user.dtos.UserDto;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.enums.SystemRole;
import com.docket.docket.user.exceptions.CannotChangeOwnSystemRoleException;
import com.docket.docket.user.exceptions.UserNotFoundException;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SystemRoleService {

    private final UserRepository users;
    private final TokenService tokenService;

    @Transactional
    public UserDto change(UUID userId, SystemRole role, User actor) {
        if (userId.equals(actor.getId())) {
            throw new CannotChangeOwnSystemRoleException();
        }
        User user = users.findById(userId).orElseThrow(UserNotFoundException::new);
        boolean demoted = user.getSystemRole() == SystemRole.ADMIN && role == SystemRole.USER;
        user.changeSystemRole(role);
        if (demoted) {
            tokenService.revokeAllOf(userId);
        }
        return user.toDto();
    }
}
