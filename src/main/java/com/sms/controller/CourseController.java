package com.sms.controller;

import com.sms.dto.request.CourseRequestDto;
import com.sms.dto.response.ApiResponse;
import com.sms.dto.response.CourseResponseDto;
import com.sms.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Slf4j
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponseDto>> createCourse(
            @Valid @RequestBody CourseRequestDto requestDto) {
        log.info("POST /api/courses - Creating course: {}", requestDto.getCourseCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created successfully",
                        courseService.createCourse(requestDto)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseResponseDto>>> getAllCourses(
            @RequestParam(required = false) String keyword) {
        List<CourseResponseDto> courses = (keyword != null && !keyword.isBlank())
                ? courseService.searchCourses(keyword)
                : courseService.getAllCourses();
        return ResponseEntity.ok(ApiResponse.success("Courses retrieved successfully", courses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponseDto>> getCourseById(@PathVariable Long id) {
        log.info("GET /api/courses/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Course retrieved successfully",
                courseService.getCourseById(id)));
    }

    @GetMapping("/code/{courseCode}")
    public ResponseEntity<ApiResponse<CourseResponseDto>> getCourseByCode(
            @PathVariable String courseCode) {
        return ResponseEntity.ok(ApiResponse.success("Course retrieved successfully",
                courseService.getCourseByCode(courseCode)));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<CourseResponseDto>>> getAvailableCourses() {
        return ResponseEntity.ok(ApiResponse.success("Available courses retrieved",
                courseService.getCoursesWithAvailableSeats()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseResponseDto>> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequestDto requestDto) {
        log.info("PUT /api/courses/{}", id);
        return ResponseEntity.ok(ApiResponse.success("Course updated successfully",
                courseService.updateCourse(id, requestDto)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Long id) {
        log.info("DELETE /api/courses/{}", id);
        courseService.deleteCourse(id);
        return ResponseEntity.ok(ApiResponse.success("Course with ID " + id + " deleted successfully"));
    }
}
