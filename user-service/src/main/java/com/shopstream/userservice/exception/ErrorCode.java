package com.shopstream.userservice.exception;

public enum ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_JSON,
    EMAIL_ALREADY_REGISTERED,
    INVALID_CREDENTIALS,
    UNAUTHORIZED,
    DATA_CONFLICT
}