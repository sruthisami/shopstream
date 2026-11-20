package com.shopstream.userservice.exception;

public enum ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_JSON,
    EMAIL_ALREADY_REGISTERED,
    INVALID_CREDENTIALS,
    UNAUTHORIZED,
    FORBIDDEN,
    ENDPOINT_NOT_FOUND,
    DATA_CONFLICT
}