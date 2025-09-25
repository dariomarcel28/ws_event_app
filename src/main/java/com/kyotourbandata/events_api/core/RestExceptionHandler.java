package com.kyotourbandata.events_api.core;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> badCreds(BadCredentialsException ex) {
        var err = ErrorInfo.of("INVALID_CREDENTIALS", "Invalid username or password");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.fail("Invalid username or password", err));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> userNotFound(UsernameNotFoundException ex) {
        var err = ErrorInfo.of("INVALID_CREDENTIALS", "Invalid username or password");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.fail("Invalid username or password", err));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> validation(MethodArgumentNotValidException ex) {
        Map<String, String> details = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
                details.put(fe.getField(), fe.getDefaultMessage())
        );
        var err = ErrorInfo.of("VALIDATION_ERROR", "Invalid input", details);
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail("Invalid input", err));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> badJson(HttpMessageNotReadableException ex) {
        var err = ErrorInfo.of("MALFORMED_JSON", "Malformed JSON body");
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail("Malformed JSON body", err));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> generic(Exception ex) {
        var err = ErrorInfo.of("INTERNAL_ERROR", "Unexpected error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail("Unexpected error", err));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> illegalArg(IllegalArgumentException ex) {
        var err = new ErrorInfo("INVALID_ARGUMENT", ex.getMessage(), null);
        return ResponseEntity.badRequest()
                .body(ApiResponse.fail(ex.getMessage(), err));
    }
}