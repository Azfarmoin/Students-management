package com.sms.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * 📝 DTO (Data Transfer Object) — used for INCOMING requests.
 *
 * WHY use DTOs instead of exposing entities directly?
 *  1. Security: You control what fields the client can send/receive.
 *  2. Flexibility: Your API contract can differ from your DB schema.
 *  3. Validation: You add validation here, not in your entity.
 *  4. Separation of concerns: API layer ≠ database layer.
 *
 * This DTO is used for:
 *  - POST /api/students  (create)
 *  - PUT  /api/students/{id} (update)
 */
@Data  // Lombok: generates getters, setters, toString, equals, hashCode
public class StudentRequestDto {

    /**
     * @NotBlank means: must not be null AND must not be empty/whitespace.
     * The message is returned to the client when validation fails.
     */
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    private String lastName;

    /**
     * @Email validates the email format (e.g., must have @ and domain).
     * @NotBlank ensures it's not empty.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    /**
     * @NotNull: value can't be null (but can't check blank since LocalDate isn't a String).
     * @Past: date must be in the past (can't enroll a student born in the future!).
     */
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    /**
     * @Pattern validates against a regex.
     * This regex allows: +92-333-1234567 or 03331234567 formats.
     * Phone is optional (not @NotBlank), so null is allowed.
     */
    @Pattern(regexp = "^[+]?[0-9\\-\\s]{7,20}$", message = "Invalid phone number format")
    private String phone;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;
}
