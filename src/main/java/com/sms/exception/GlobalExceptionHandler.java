package com.sms.exception;

import com.sms.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 🛡️ Global Exception Handler — Catches ALL exceptions across the entire app.
 *
 * Without this, Spring would return an ugly 500 error page for every exception.
 * With this, every exception is caught, logged, and converted to a clean JSON response.
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody
 *   → It wraps every controller and intercepts exceptions globally.
 *   → @ResponseBody means it returns JSON (not a view/template).
 *
 * @Slf4j (Lombok) → injects a `log` variable for logging.
 *   Use: log.error("Something went wrong: {}", message);
 *
 * HOW IT WORKS:
 *   1. Exception is thrown anywhere in the app
 *   2. Spring looks for a matching @ExceptionHandler method here
 *   3. That method converts the exception to a JSON response
 *   4. Client gets a proper HTTP status + error message
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ─── 404 Not Found ───────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    // ─── 409 Conflict ────────────────────────────────────────
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateResource(DuplicateResourceException ex) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }

    // ─── 400 Bad Request (business logic) ────────────────────
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(BadRequestException ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * ─── 400 Validation Errors ───────────────────────────────
     * This fires when @Valid fails on a @RequestBody.
     *
     * Example: Client sends { "firstName": "" } → @NotBlank fails.
     *
     * We return a map of field → error message:
     * {
     *   "success": false,
     *   "message": "Validation failed",
     *   "data": {
     *     "firstName": "First name is required",
     *     "email": "Please provide a valid email address"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        // Loop through all failed validations and collect field + message
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Validation failed: {}", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Map<String, String>>builder()
                        .success(false)
                        .message("Validation failed. Please fix the errors and try again.")
                        .data(errors)
                        .build());
    }

    /**
     * ─── 500 Internal Server Error ───────────────────────────
     * Catch-all for any unexpected exception.
     * We log the full stack trace but only return a generic message
     * to the client (don't expose internal details for security!).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(
                    "An unexpected error occurred. Please try again later."));
    }
}
