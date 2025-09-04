package com.govind.tasks_tracker.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

/**
 * Global exception translation to a stable error payload.
 *
 * <p>Add more handlers as your API grows (e.g., validation, not-found, etc.).
 * Keep messages user-friendly; avoid leaking internals in production.</p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Maps {@link IllegalArgumentException} to a 400 Bad Request with a structured body.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(
            IllegalArgumentException ex,
            WebRequest request
    ) {
        ErrorResponseDto body = new ErrorResponseDto(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                request.getDescription(false) // URI/description without client details
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
