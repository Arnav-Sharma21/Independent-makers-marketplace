package edu.sst.independentmakersmarketplace.dto;

import java.util.Map;

/**
 * Standardized JSON error payload returned by {@code GlobalExceptionHandler}.
 */
public record ErrorResponse(
        int status,
        String message,
        String path,
        Map<String, String> errors
) {
}
