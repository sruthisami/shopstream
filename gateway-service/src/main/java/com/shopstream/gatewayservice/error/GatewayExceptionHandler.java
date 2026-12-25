package com.shopstream.gatewayservice.error;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GatewayExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GatewayExceptionHandler.class);

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<String> handleDownstream(ResourceAccessException ex, HttpServletRequest request) {
        // Check the timeout classes first: a connect timeout also has a ConnectException in its chain.
        boolean timeout = hasCause(ex, HttpTimeoutException.class)
                || hasCause(ex, SocketTimeoutException.class);
        log.warn("Downstream call failed for {} {}: {}", request.getMethod(), request.getRequestURI(), chain(ex));
        if (timeout) {
            return build(HttpStatus.GATEWAY_TIMEOUT, "DOWNSTREAM_TIMEOUT",
                    "The service did not answer in time.", request);
        }
        return build(HttpStatus.BAD_GATEWAY, "DOWNSTREAM_ERROR",
                "The service is not available.", request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<String> handleNotFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "NOT_FOUND",
                "No route matches this request.", request);
    }

    private static ResponseEntity<String> build(HttpStatus status, String code, String message,
                                                HttpServletRequest request) {
        String body = ApiErrorBody.json(status.value(), status.getReasonPhrase(), code, message,
                request.getRequestURI());
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }

    private static boolean hasCause(Throwable error, Class<? extends Throwable> type) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < 10; depth++) {
            if (type.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static String chain(Throwable error) {
        StringBuilder sb = new StringBuilder();
        Throwable current = error;
        for (int depth = 0; current != null && depth < 10; depth++) {
            if (!sb.isEmpty()) {
                sb.append(" <- ");
            }
            sb.append(current.getClass().getSimpleName());
            current = current.getCause();
        }
        return sb.toString();
    }
}
