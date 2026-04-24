package com.sms.controller;

import com.sms.dto.request.EnrollmentRequestDto;
import com.sms.dto.response.ApiResponse;
import com.sms.dto.response.EnrollmentResponseDto;
import com.sms.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Slf4j
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    /** POST /api/enrollments — Enroll a student in a course */
    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> enrollStudent(
            @Valid @RequestBody EnrollmentRequestDto requestDto) {
        log.info("POST /api/enrollments - Student {} → Course {}",
                requestDto.getStudentId(), requestDto.getCourseId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student enrolled successfully",
                        enrollmentService.enrollStudent(requestDto)));
    }

    /** GET /api/enrollments — Get all enrollments */
    @GetMapping
    public ResponseEntity<ApiResponse<List<EnrollmentResponseDto>>> getAllEnrollments() {
        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved successfully",
                enrollmentService.getAllEnrollments()));
    }

    /** GET /api/enrollments/{id} — Get enrollment by ID */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> getEnrollmentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Enrollment retrieved successfully",
                enrollmentService.getEnrollmentById(id)));
    }

    /** GET /api/enrollments/student/{studentId} — All courses for a student */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponseDto>>> getByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Student enrollments retrieved",
                enrollmentService.getEnrollmentsByStudent(studentId)));
    }

    /** GET /api/enrollments/course/{courseId} — All students in a course */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse<List<EnrollmentResponseDto>>> getByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Course enrollments retrieved",
                enrollmentService.getEnrollmentsByCourse(courseId)));
    }

    /** PATCH /api/enrollments/{id}/drop — Drop an enrollment */
    @PatchMapping("/{id}/drop")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> dropEnrollment(
            @PathVariable Long id) {
        log.info("PATCH /api/enrollments/{}/drop", id);
        return ResponseEntity.ok(ApiResponse.success("Enrollment dropped successfully",
                enrollmentService.dropEnrollment(id)));
    }

    /** PATCH /api/enrollments/{id}/grade?grade=A — Assign a grade */
    @PatchMapping("/{id}/grade")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> updateGrade(
            @PathVariable Long id,
            @RequestParam String grade) {
        log.info("PATCH /api/enrollments/{}/grade?grade={}", id, grade);
        return ResponseEntity.ok(ApiResponse.success("Grade assigned successfully",
                enrollmentService.updateGrade(id, grade)));
    }
}
