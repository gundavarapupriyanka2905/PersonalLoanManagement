package com.plms.common.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String code,
        String message,
        String correlationId,
        List<FieldValidationError> fieldErrors
) {
    public static ApiError of(int status, String code, String message, String correlationId) {
        return new ApiError(Instant.now(), status, code, message, correlationId, List.of());
    }
    public static ApiError of(int status, String code, String message, String correlationId,
                              List<FieldValidationError> fieldErrors) {
        return new ApiError(Instant.now(), status, code, message, correlationId, fieldErrors);
    }
}
