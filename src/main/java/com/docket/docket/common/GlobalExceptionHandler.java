package com.docket.docket.common;

import java.net.URI;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.docket.docket.common.exceptions.BusinessRuleException;
import com.docket.docket.common.exceptions.ConflictException;
import com.docket.docket.common.exceptions.DomainException;
import com.docket.docket.common.exceptions.ForbiddenException;
import com.docket.docket.common.exceptions.NotFoundException;
import com.docket.docket.common.exceptions.UnauthorizedException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public static final String CODE = "code";

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ProblemDetail> handleDomain(DomainException e, HttpServletRequest request) {
        HttpStatus status = switch (e) {
            case NotFoundException n -> HttpStatus.NOT_FOUND;
            case ConflictException c -> HttpStatus.CONFLICT;
            case UnauthorizedException u -> HttpStatus.UNAUTHORIZED;
            case ForbiddenException f -> HttpStatus.FORBIDDEN;
            case BusinessRuleException b -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
        return problem(request, status, e.getCode(), e.getMessage());
    }

    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    void rethrowSecurity(RuntimeException e) {
        throw e;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> handleUnexpected(Exception e, HttpServletRequest request) {
        logger.error("Unhandled exception", e);
        return problem(request, HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Unexpected error");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = ex.getBody();
        body.setProperty(CODE, "validation_failed");
        body.setProperty("errors", ex.getBindingResult().getAllErrors().stream()
            .map(GlobalExceptionHandler::toFieldMessage)
            .toList());
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    private static Map<String, String> toFieldMessage(ObjectError error) {
        String field = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
        return Map.of("field", field, "message", Objects.requireNonNullElse(error.getDefaultMessage(), "invalid"));
    }

    private static ResponseEntity<ProblemDetail> problem(HttpServletRequest request, HttpStatus status, String code,
            String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setInstance(URI.create(request.getRequestURI()));
        body.setProperty(CODE, code);
        return ResponseEntity.status(status).body(body);
    }
}
