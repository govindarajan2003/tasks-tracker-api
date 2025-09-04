package com.govind.tasks_tracker.common.exception;

/**
 * Standard error payload returned by the global exception handler.
 * Keep messages user-friendly; avoid exposing internals.
 */
public record ErrorResponseDto(
        int status,
        String message,
        String details
) { }
