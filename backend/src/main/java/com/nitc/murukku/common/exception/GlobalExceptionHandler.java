package com.nitc.murukku.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex, HttpServletRequest req) {
        String traceId = MDC.get("traceId");
        log.warn("Business exception [traceId={}]: {}", traceId, ex.getMessage());
        ErrorResponse err = new ErrorResponse(
            Instant.now(), ex.getStatus().value(), ex.getCode(), ex.getMessage(), List.of(), traceId
        );
        return ResponseEntity.status(ex.getStatus()).body(err);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        String traceId = MDC.get("traceId");
        List<ErrorResponse.FieldErrorItem> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> new ErrorResponse.FieldErrorItem(fe.getField(), fe.getDefaultMessage()))
            .toList();

        ErrorResponse err = new ErrorResponse(
            Instant.now(), HttpStatus.BAD_REQUEST.value(), "VALIDATION_FAILED", "Input validation failed", fieldErrors, traceId
        );
        return ResponseEntity.badRequest().body(err);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        String traceId = MDC.get("traceId");
        ErrorResponse err = new ErrorResponse(
            Instant.now(), HttpStatus.FORBIDDEN.value(), "FORBIDDEN", ex.getMessage(), List.of(), traceId
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex) {
        String traceId = MDC.get("traceId");
        ErrorResponse err = new ErrorResponse(
            Instant.now(), HttpStatus.UNAUTHORIZED.value(), "UNAUTHORIZED", ex.getMessage(), List.of(), traceId
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        String traceId = MDC.get("traceId");
        log.error("Data integrity violation [traceId={}]: {}", traceId, ex.getMessage());
        ErrorResponse err = new ErrorResponse(
            Instant.now(), HttpStatus.CONFLICT.value(), "DATA_INTEGRITY_VIOLATION",
            "Database constraint violated or invalid references", List.of(), traceId
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(err);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
        String traceId = MDC.get("traceId");
        log.error("Unhandled exception [traceId={}]: ", traceId, ex);
        ErrorResponse err = new ErrorResponse(
            Instant.now(), HttpStatus.INTERNAL_SERVER_ERROR.value(), "INTERNAL_SERVER_ERROR",
            ex.getMessage() != null ? ex.getMessage() : "An unexpected server error occurred", List.of(), traceId
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
    }
}
