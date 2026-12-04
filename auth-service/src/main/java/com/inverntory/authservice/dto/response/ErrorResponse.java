package com.inverntory.authservice.dto.response;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors   // null unless validation failed
) {
    public static ErrorResponse of(HttpStatus status, String message, String path) {
        return new ErrorResponse(Instant.now(), status.value(),
                status.getReasonPhrase(), message, path, null);
    }

    public static ErrorResponse of(HttpStatus status, String message, String path,
                                   Map<String, String> validationErrors) {
        return new ErrorResponse(Instant.now(), status.value(),
                status.getReasonPhrase(), message, path, validationErrors);
    }
}