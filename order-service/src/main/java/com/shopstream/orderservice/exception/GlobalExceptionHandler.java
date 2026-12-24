package com.shopstream.orderservice.exception;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---- our own exceptions ----

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(CartEmptyException.class)
    public ResponseEntity<ApiError> handleCartEmpty(CartEmptyException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.CART_EMPTY, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ProductUnavailableException.class)
    public ResponseEntity<ApiError> handleProductUnavailable(ProductUnavailableException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.PRODUCT_UNAVAILABLE, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiError> handleInsufficientStock(InsufficientStockException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.INSUFFICIENT_STOCK, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(OrderTotalTooLargeException.class)
    public ResponseEntity<ApiError> handleOrderTotalTooLarge(OrderTotalTooLargeException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.ORDER_TOTAL_TOO_LARGE, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(DownstreamHttpException.class)
    public ResponseEntity<ApiError> handleDownstreamHttp(DownstreamHttpException ex, HttpServletRequest request) {
        log.error("Unexpected answer on {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_GATEWAY, ErrorCode.DOWNSTREAM_ERROR,
                "The " + ex.getService() + " service returned an unexpected response", request.getRequestURI());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> handleFeign(FeignException ex, HttpServletRequest request) {
        if (isTimeout(ex)) {
            log.warn("Downstream timeout on {}", request.getRequestURI(), ex);
            return build(HttpStatus.GATEWAY_TIMEOUT, ErrorCode.DOWNSTREAM_TIMEOUT,
                    "A service behind the Order Service did not answer in time", request.getRequestURI());
        }
        log.error("Downstream call failed on {}", request.getRequestURI(), ex);
        return build(HttpStatus.BAD_GATEWAY, ErrorCode.DOWNSTREAM_ERROR,
                "A service behind the Order Service could not be reached", request.getRequestURI());
    }

    private static boolean isTimeout(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof java.net.SocketTimeoutException || t instanceof java.net.http.HttpTimeoutException) {
                return true;
            }
        }
        return false;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataConflict(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation on {}", request.getRequestURI(), ex);
        return build(HttpStatus.CONFLICT, ErrorCode.DATA_CONFLICT,
                "The request conflicts with existing data", request.getRequestURI());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "Authentication required", request.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN,
                "You do not have permission to perform this action", request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                "An unexpected error occurred", request.getRequestURI());
    }

    // ---- Spring's own exceptions ----

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return respond(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED,
                "Validation failed", request, headers, fieldErrors);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(HttpStatus.BAD_REQUEST, ErrorCode.MALFORMED_JSON,
                "Malformed JSON request", request, headers, Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_PARAMETER,
                "Invalid value for parameter '" + ex.getPropertyName() + "'", request, headers, Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        ErrorCode code;
        String message;
        switch (status) {
            case NOT_FOUND -> {
                code = ErrorCode.ENDPOINT_NOT_FOUND;
                message = "No endpoint matches this request";
            }
            case METHOD_NOT_ALLOWED -> {
                code = ErrorCode.METHOD_NOT_ALLOWED;
                message = "HTTP method not supported for this endpoint";
            }
            case UNSUPPORTED_MEDIA_TYPE -> {
                code = ErrorCode.UNSUPPORTED_MEDIA_TYPE;
                message = "Content type not supported";
            }
            case BAD_REQUEST -> {
                code = ErrorCode.INVALID_PARAMETER;
                message = "Invalid request";
            }
            default -> {
                // Any other 4xx is a problem with the request; any other 5xx is ours.
                code = status.is4xxClientError() ? ErrorCode.INVALID_PARAMETER : ErrorCode.INTERNAL_ERROR;
                message = status.getReasonPhrase();
            }
        }
        return respond(status, code, message, request, headers, Map.of());
    }

    // ---- helpers ----

    private ResponseEntity<ApiError> build(HttpStatus status, ErrorCode code, String message, String path) {
        return ResponseEntity.status(status).body(ApiError.of(status, code, message, path, Map.of()));
    }

    private ResponseEntity<Object> respond(HttpStatus status, ErrorCode code, String message,
                                           WebRequest request, HttpHeaders headers, Map<String, String> fieldErrors) {
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        return ResponseEntity.status(status).headers(headers)
                .body(ApiError.of(status, code, message, path, fieldErrors));
    }
}