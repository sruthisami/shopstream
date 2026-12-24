package com.shopstream.productservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(InvalidCategoryException.class)
    public ResponseEntity<ApiError> handleInvalidCategory(InvalidCategoryException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_CATEGORY, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(DuplicateCategoryException.class)
    public ResponseEntity<ApiError> handleDuplicateCategory(DuplicateCategoryException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.CATEGORY_ALREADY_EXISTS, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(CategoryInUseException.class)
    public ResponseEntity<ApiError> handleCategoryInUse(CategoryInUseException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorCode.CATEGORY_IN_USE, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation on {}", request.getRequestURI(), ex);
        return build(HttpStatus.CONFLICT, ErrorCode.DATA_CONFLICT, "The request conflicts with existing data",
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(InvalidSortException.class)
    public ResponseEntity<ApiError> handleInvalidSort(InvalidSortException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_SORT_FIELD, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "Authentication required", request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN,
                "You do not have permission to perform this action", request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR, "An unexpected error occurred",
                request.getRequestURI(), Map.of());
    }

    // Spring's own exceptions (inherited from ResponseEntityExceptionHandler)

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return buildObject(status, ErrorCode.VALIDATION_FAILED, "Validation failed", headers, request, fieldErrors);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        return buildObject(status, ErrorCode.MALFORMED_JSON, "Malformed JSON request", headers, request, Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        ErrorCode code;
        String message;
        if (ex instanceof HttpRequestMethodNotSupportedException e) {
            code = ErrorCode.METHOD_NOT_ALLOWED;
            message = "Method " + e.getMethod() + " is not supported for this endpoint";
        } else if (ex instanceof HttpMediaTypeNotSupportedException e) {
            code = ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            message = "Content type " + e.getContentType() + " is not supported";
        } else if (ex instanceof NoResourceFoundException || ex instanceof NoHandlerFoundException) {
            code = ErrorCode.ENDPOINT_NOT_FOUND;
            message = "No endpoint found for this path";
        } else if (ex instanceof MethodArgumentTypeMismatchException e) {
            code = ErrorCode.INVALID_PARAMETER;
            message = "Invalid value for parameter '" + e.getName() + "'";
        } else if (status.is5xxServerError()) {
            log.error("Server error on {}", requestPath(request), ex);
            code = ErrorCode.INTERNAL_ERROR;
            message = "An unexpected error occurred";
        } else {
            code = ErrorCode.INVALID_PARAMETER;
            message = body instanceof ProblemDetail problem && problem.getDetail() != null
                    ? problem.getDetail() : "Invalid request";
        }
        return buildObject(status, code, message, headers, request, Map.of());
    }

    private ResponseEntity<Object> buildObject(HttpStatusCode status, ErrorCode code, String message,
                                               HttpHeaders headers, WebRequest request,
                                               Map<String, String> fieldErrors) {
        ApiError body = apiError(status, code, message, requestPath(request), fieldErrors);
        return ResponseEntity.status(status).headers(headers).body(body);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, ErrorCode code, String message,
                                           String path, Map<String, String> fieldErrors) {
        return ResponseEntity.status(status).body(apiError(status, code, message, path, fieldErrors));
    }

    private ApiError apiError(HttpStatusCode status, ErrorCode code, String message,
                              String path, Map<String, String> fieldErrors) {
        String reason = HttpStatus.valueOf(status.value()).getReasonPhrase();
        return new ApiError(Instant.now(), status.value(), reason, code, message, path, fieldErrors);
    }

    private String requestPath(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
