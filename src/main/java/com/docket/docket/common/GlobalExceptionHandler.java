package com.docket.docket.common;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.docket.docket.common.api.ApiError;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.common.exceptions.BusinessRuleException;
import com.docket.docket.common.exceptions.ConflictException;
import com.docket.docket.common.exceptions.DomainException;
import com.docket.docket.common.exceptions.ForbiddenException;
import com.docket.docket.common.exceptions.NotFoundException;
import com.docket.docket.common.exceptions.UnauthorizedException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ApiResponse<Void>> handleDomain(DomainException e) {
        HttpStatus status = switch (e) {
            case NotFoundException n -> HttpStatus.NOT_FOUND;
            case ConflictException c -> HttpStatus.CONFLICT;
            case UnauthorizedException u -> HttpStatus.UNAUTHORIZED;
            case ForbiddenException f -> HttpStatus.FORBIDDEN;
            case BusinessRuleException b -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
        return ResponseEntity.status(status).body(ApiResponse.fail(ApiError.of(e.getCode(), e.getMessage())));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> handleInvalid(MethodArgumentNotValidException e) {
        List<ApiError.Detail> details = e.getBindingResult().getAllErrors().stream()
            .map(GlobalExceptionHandler::toDetail)
            .toList();
        return ResponseEntity.badRequest()
            .body(ApiResponse.fail(new ApiError("validation_failed", "Validation failed", details)));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, TypeMismatchException.class})
    ResponseEntity<ApiResponse<Void>> handleUnreadable(Exception e) {
        return ResponseEntity.badRequest().body(ApiResponse.fail(errorFor(HttpStatus.BAD_REQUEST)));
    }

    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    void rethrowSecurity(RuntimeException e) {
        throw e;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
        if (e instanceof ErrorResponse framework && !framework.getStatusCode().is5xxServerError()) {
            HttpStatusCode status = framework.getStatusCode();
            return ResponseEntity.status(status)
                .headers(framework.getHeaders())
                .body(ApiResponse.fail(errorFor(status)));
        }
        log.error("Unhandled exception", e);
        return ResponseEntity.internalServerError()
            .body(ApiResponse.fail(ApiError.of("internal_error", "Unexpected error")));
    }

    private static ApiError errorFor(HttpStatusCode code) {
        HttpStatus status = HttpStatus.resolve(code.value());
        if (status == null) {
            return ApiError.of("request_failed", "Request failed");
        }
        return ApiError.of(status.name().toLowerCase(), status.getReasonPhrase());
    }

    private static ApiError.Detail toDetail(ObjectError error) {
        String field = error instanceof FieldError fieldError ? fieldError.getField() : error.getObjectName();
        return new ApiError.Detail(field, Objects.requireNonNullElse(error.getDefaultMessage(), "invalid"));
    }
}
