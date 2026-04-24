package com.sms.exception;

/**
 * 💥 Thrown when trying to create a resource that already exists.
 * Maps to HTTP 409 Conflict in the GlobalExceptionHandler.
 *
 * Usage examples:
 *   throw new DuplicateResourceException("Email 'ali@example.com' is already registered");
 *   throw new DuplicateResourceException("Student is already enrolled in this course");
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
