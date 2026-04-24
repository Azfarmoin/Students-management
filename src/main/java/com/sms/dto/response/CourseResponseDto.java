package com.sms.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * 📤 CourseResponseDto — What we send back when clients ask for course data.
 *
 * Client receives:
 * {
 *   "id": 1,
 *   "courseCode": "CS101",
 *   "name": "Introduction to Programming",
 *   "description": "...",
 *   "credits": 3,
 *   "maxCapacity": 30,
 *   "currentEnrollments": 12,    ← how many students are enrolled
 *   "availableSeats": 18         ← maxCapacity - currentEnrollments
 * }
 */
@Data
@Builder
public class CourseResponseDto {

    private Long id;
    private String courseCode;
    private String name;
    private String description;
    private Integer credits;
    private Integer maxCapacity;
    private int currentEnrollments;  // Computed from enrollments list
    private int availableSeats;      // maxCapacity - currentEnrollments
}
