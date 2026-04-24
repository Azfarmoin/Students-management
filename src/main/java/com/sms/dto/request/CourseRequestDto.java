package com.sms.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 📝 CourseRequestDto — Incoming data for creating/updating a Course.
 *
 * Client sends this JSON:
 * {
 *   "courseCode": "CS101",
 *   "name": "Introduction to Programming",
 *   "description": "Learn the basics of programming",
 *   "credits": 3,
 *   "maxCapacity": 30
 * }
 */
@Data
public class CourseRequestDto {

    @NotBlank(message = "Course code is required")
    @Size(min = 2, max = 20, message = "Course code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z]{2,6}[0-9]{2,4}$", 
             message = "Course code must be like CS101, MATH201 (letters followed by numbers)")
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(min = 3, max = 200, message = "Course name must be between 3 and 200 characters")
    private String name;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    /**
     * @Min/@Max: numeric range validation.
     * Credits must be between 1 and 6.
     */
    @NotNull(message = "Credits are required")
    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 6, message = "Credits cannot exceed 6")
    private Integer credits;

    @NotNull(message = "Max capacity is required")
    @Min(value = 1, message = "Max capacity must be at least 1")
    @Max(value = 500, message = "Max capacity cannot exceed 500")
    private Integer maxCapacity;
}
