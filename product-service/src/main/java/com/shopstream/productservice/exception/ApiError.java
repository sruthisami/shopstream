package com.shopstream.productservice.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(description = "Error body returned by every failing request")
public record ApiError(
        @Schema(description = "When the error was produced (UTC)", example = "2026-11-17T07:06:13.577Z")
        Instant timestamp,
        @Schema(description = "HTTP status code", example = "404")
        int status,
        @Schema(description = "HTTP reason phrase", example = "Not Found")
        String error,
        @Schema(description = "Stable machine-readable error code; branch on this, not on the message")
        ErrorCode code,
        @Schema(description = "Human-readable explanation; wording may change", example = "Product not found with id 42")
        String message,
        @Schema(description = "Request path that failed", example = "/products/42")
        String path,
        @Schema(description = "Per-field validation messages (only for VALIDATION_FAILED, otherwise empty)",
                example = "{\"name\": \"must not be blank\"}")
        Map<String, String> fieldErrors) {
}
