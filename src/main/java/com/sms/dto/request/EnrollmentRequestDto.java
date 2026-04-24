package com.sms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 📝 EnrollmentRequestDto — Used when enrolling a student in a course.
 *
 * Client sends this JSON:
 * {
 *   "studentId": 1,
 *   "courseId": 3
 * }
 *
 * Simple but important! The service will:
 *  1. Verify the student exists
 *  2. Verify the course exists
 *  3. Check the course has capacity
 *  4. Check the student isn't already enrolled
 *  5. Create and save the enrollment
 */
@Data
public class EnrollmentRequestDto {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;
}
