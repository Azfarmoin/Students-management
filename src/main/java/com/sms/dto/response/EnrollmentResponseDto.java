package com.sms.dto.response;

import com.sms.model.Enrollment.EnrollmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 📤 EnrollmentResponseDto — What we send back for enrollment data.
 *
 * Notice: We include student and course info directly (not nested objects).
 * This is called "flattening" — it's simpler for frontend to consume.
 *
 * Client receives:
 * {
 *   "id": 1,
 *   "studentId": 5,
 *   "studentName": "Ali Ahmed",
 *   "courseId": 3,
 *   "courseName": "CS101 - Introduction to Programming",
 *   "enrollmentDate": "2024-01-15T10:30:00",
 *   "status": "ACTIVE",
 *   "grade": null
 * }
 */
@Data
@Builder
public class EnrollmentResponseDto {

    private Long id;

    // Student info (flattened — no nested StudentResponseDto object)
    private Long studentId;
    private String studentName;    // "Ali Ahmed"

    // Course info (flattened)
    private Long courseId;
    private String courseName;     // "CS101 - Introduction to Programming"

    private LocalDateTime enrollmentDate;
    private EnrollmentStatus status;
    private String grade;
}
