package com.prepdeploy.exception;

import java.time.Instant;
import java.util.Map;

/**
 * The one error format used by every endpoint.
 *
 * @param fieldErrors field name to message; empty unless request validation failed
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors) {
}
