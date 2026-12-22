package com.mediaportal.dto;

import java.time.Instant;
import java.util.List;

/**
 * Uniform error body returned by every endpoint.
 *
 * @param timestamp   when the error happened
 * @param status      HTTP status code
 * @param error       HTTP status reason phrase
 * @param message     human-readable description of the problem
 * @param path        request path
 * @param fieldErrors validation errors per field; empty when the error is not about request fields
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldViolation> fieldErrors) {

    public record FieldViolation(String field, String message) {
    }
}
