package com.sms.exception;

/**
 * 💥 Thrown when the request is invalid for business logic reasons.
 * Maps to HTTP 400 Bad Request in the GlobalExceptionHandler.
 *
 * Usage examples:
 *   throw new BadRequestException("Course CS101 is full (30/30 students enrolled)");
 *   throw new BadRequestException("Cannot enroll in a dropped course");
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
