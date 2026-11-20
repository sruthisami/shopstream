package com.shopstream.userservice.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(description = "Error body returned by every failing request")
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        @Schema(description = "Stable machine-readable error code; branch on this, not on the message")
        ErrorCode code,
        String message,
        String path,
        Map<String, String> fieldErrors) {
}
