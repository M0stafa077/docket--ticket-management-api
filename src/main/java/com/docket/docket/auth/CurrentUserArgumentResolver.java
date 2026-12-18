package com.docket.docket.auth;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.auth.exceptions.AuthenticationRequiredException;
import com.docket.docket.user.entities.User;
import com.docket.docket.user.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final UserRepository users;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
            && parameter.getParameterType().equals(User.class);
    }

    @Override
    public User resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        return Optional.ofNullable(webRequest.getUserPrincipal())
            .map(Principal::getName)
            .map(UUID::fromString)
            .flatMap(users::findById)
            .orElseThrow(AuthenticationRequiredException::new);
    }
}
