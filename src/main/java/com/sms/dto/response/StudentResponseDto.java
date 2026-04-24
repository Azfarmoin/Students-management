package com.sms.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/**
 * 📤 StudentResponseDto — What we send BACK to the client.
 *
 * This is the "outgoing" DTO. When a client calls GET /students/1,
 * we return this object as JSON — not the raw Student entity.
 *
 * Advantages:
 *  - We can include computed fields (like fullName)
 *  - We can exclude sensitive internal fields
 *  - We can reshape the data for the frontend
 *
 * Client receives this JSON:
 * {
 *   "id": 1,
 *   "firstName": "Ali",
 *   "lastName": "Ahmed",
 *   "fullName": "Ali Ahmed",   ← computed field, not in DB
 *   "email": "ali@example.com",
 *   "dateOfBirth": "2000-05-15",
 *   "phone": "03001234567",
 *   "address": "Karachi, Pakistan",
 *   "totalEnrollments": 3      ← computed field
 * }
 */
@Data
@Builder
public class StudentResponseDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;      // Computed: firstName + " " + lastName
    private String email;
    private LocalDate dateOfBirth;
    private String phone;
    private String address;
    private int totalEnrollments; // How many courses is this student enrolled in?
}
