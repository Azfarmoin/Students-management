package com.sms.controller;

import com.sms.dto.request.StudentRequestDto;
import com.sms.dto.response.ApiResponse;
import com.sms.dto.response.StudentResponseDto;
import com.sms.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 🌐 StudentController — REST API endpoints for Student operations.
 *
 * @RestController = @Controller + @ResponseBody
 *   → Every method returns data (JSON) instead of a view template.
 *   → Spring automatically converts return objects to JSON.
 *
 * @RequestMapping("/api/students") → All endpoints in this class
 *   start with /api/students (e.g., /api/students, /api/students/1).
 *
 * @RequiredArgsConstructor → Injects StudentService via constructor.
 *
 * IMPORTANT: Controllers should have NO business logic.
 *   - Receive the request
 *   - Call the service
 *   - Return the response
 *   That's it!
 *
 * HTTP METHODS:
 *   GET    → Retrieve data (safe, no side effects)
 *   POST   → Create new resource
 *   PUT    → Replace/update a resource
 *   DELETE → Remove a resource
 *
 * ResponseEntity<T> → allows you to set the HTTP status code + body.
 *   ResponseEntity.ok(data)                → 200 OK + body
 *   ResponseEntity.status(201).body(data)  → 201 Created + body
 *   ResponseEntity.noContent().build()     → 204 No Content (no body)
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

    private final StudentService studentService;

    /**
     * POST /api/students
     * Create a new student.
     *
     * @RequestBody → Spring reads JSON from request body and converts to DTO.
     * @Valid → Triggers validation annotations on the DTO.
     *   If validation fails, MethodArgumentNotValidException is thrown
     *   and caught by GlobalExceptionHandler → 400 response.
     *
     * Returns: 201 Created + student data
     */
    @PostMapping
    public ResponseEntity<ApiResponse<StudentResponseDto>> createStudent(
            @Valid @RequestBody StudentRequestDto requestDto) {

        log.info("POST /api/students - Creating student: {}", requestDto.getEmail());

        StudentResponseDto student = studentService.createStudent(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)  // 201
                .body(ApiResponse.success("Student created successfully", student));
    }

    /**
     * GET /api/students
     * Get all students.
     *
     * @RequestParam(required = false) keyword → optional query parameter.
     *   /api/students           → returns all students
     *   /api/students?keyword=ali → returns students matching "ali"
     *
     * Returns: 200 OK + list of students
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentResponseDto>>> getAllStudents(
            @RequestParam(required = false) String keyword) {

        List<StudentResponseDto> students;

        if (keyword != null && !keyword.trim().isEmpty()) {
            log.info("GET /api/students?keyword={}", keyword);
            students = studentService.searchStudents(keyword.trim());
        } else {
            log.info("GET /api/students - Fetching all students");
            students = studentService.getAllStudents();
        }

        return ResponseEntity.ok(
            ApiResponse.success("Students retrieved successfully", students)
        );
    }

    /**
     * GET /api/students/{id}
     * Get a single student by ID.
     *
     * @PathVariable → binds the {id} in the URL to the `id` parameter.
     *   GET /api/students/5 → id = 5
     *
     * Returns: 200 OK + student data, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponseDto>> getStudentById(
            @PathVariable Long id) {

        log.info("GET /api/students/{}", id);
        StudentResponseDto student = studentService.getStudentById(id);

        return ResponseEntity.ok(
            ApiResponse.success("Student retrieved successfully", student)
        );
    }

    /**
     * PUT /api/students/{id}
     * Update an existing student.
     *
     * Returns: 200 OK + updated student data
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponseDto>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDto requestDto) {

        log.info("PUT /api/students/{}", id);
        StudentResponseDto updated = studentService.updateStudent(id, requestDto);

        return ResponseEntity.ok(
            ApiResponse.success("Student updated successfully", updated)
        );
    }

    /**
     * DELETE /api/students/{id}
     * Delete a student (and their enrollments due to CASCADE).
     *
     * Returns: 200 OK + success message (no data body)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        log.info("DELETE /api/students/{}", id);
        studentService.deleteStudent(id);

        return ResponseEntity.ok(
            ApiResponse.success("Student with ID " + id + " deleted successfully")
        );
    }
}
