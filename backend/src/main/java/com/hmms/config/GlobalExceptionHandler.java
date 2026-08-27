package com.hmms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * Catches any unhandled exception thrown from controllers/services and
 * always returns a clean JSON response instead of the default Spring
 * Boot HTML "Whitelabel Error Page".
 *
 * Without this, the frontend's res.json() call fails to parse the HTML
 * error page and the UI just shows a generic "Server error" message,
 * hiding the real cause. Now the actual message gets through.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAnyException(Exception ex) {
        // Print the full error to the backend console so it's easy to find the real cause
        log.error("Unhandled exception while processing request", ex);

        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("message", ex.getMessage() != null ? ex.getMessage() : "Something went wrong on the server.");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
