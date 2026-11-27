package com.nitc.murukku.common.exception;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
    Instant timestamp,
    int status,
    String code,
    String message,
    List<FieldErrorItem> fieldErrors,
    String traceId
) {
    public record FieldErrorItem(String field, String message) {}
}
