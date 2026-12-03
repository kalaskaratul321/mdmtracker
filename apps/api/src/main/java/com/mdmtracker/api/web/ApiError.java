package com.mdmtracker.api.web;

import java.util.Map;

/** Error envelope from the architecture document: code, message, fieldErrors, correlationId. */
public record ApiError(String code, String message, Map<String, String> fieldErrors, String correlationId) {

    public static ApiError of(String code, String message) {
        return new ApiError(code, message, Map.of(), CorrelationIdFilter.current());
    }
}
