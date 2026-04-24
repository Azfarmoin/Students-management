package com.sms.service;

import com.sms.dto.request.CourseRequestDto;
import com.sms.dto.response.CourseResponseDto;
import com.sms.exception.BadRequestException;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Course;
import com.sms.repository.CourseRepository;
import com.sms.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 🔧 CourseServiceImpl — All business logic for courses.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    @Transactional
    public CourseResponseDto createCourse(CourseRequestDto requestDto) {
        log.info("Creating course with code: {}", requestDto.getCourseCode());

        // Check for duplicate course code
        if (courseRepository.existsByCourseCode(requestDto.getCourseCode())) {
            throw new DuplicateResourceException(
                "Course code '" + requestDto.getCourseCode() + "' already exists"
            );
        }

        Course course = Course.builder()
                .courseCode(requestDto.getCourseCode())
                .name(requestDto.getName())
                .description(requestDto.getDescription())
                .credits(requestDto.getCredits())
                .maxCapacity(requestDto.getMaxCapacity())
                .build();

        Course savedCourse = courseRepository.save(course);
        log.info("Course created successfully with ID: {}", savedCourse.getId());
        return mapToResponseDto(savedCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDto getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));
        return mapToResponseDto(course);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDto getCourseByCode(String courseCode) {
        Course course = courseRepository.findByCourseCode(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "courseCode", courseCode));
        return mapToResponseDto(course);
    }

    @Override
    @Transactional
    public CourseResponseDto updateCourse(Long id, CourseRequestDto requestDto) {
        log.info("Updating course with ID: {}", id);

        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", id));

        // Check new code not taken by another course
        if (!existingCourse.getCourseCode().equals(requestDto.getCourseCode()) &&
                courseRepository.existsByCourseCode(requestDto.getCourseCode())) {
            throw new DuplicateResourceException(
                "Course code '" + requestDto.getCourseCode() + "' is already in use"
            );
        }

        // Can't reduce capacity below current enrollment count
        long activeEnrollments = enrollmentRepository.countActiveEnrollmentsByCourseId(id);
        if (requestDto.getMaxCapacity() < activeEnrollments) {
            throw new BadRequestException(
                "Cannot reduce capacity to " + requestDto.getMaxCapacity() +
                ". Course currently has " + activeEnrollments + " active enrollments."
            );
        }

        existingCourse.setCourseCode(requestDto.getCourseCode());
        existingCourse.setName(requestDto.getName());
        existingCourse.setDescription(requestDto.getDescription());
        existingCourse.setCredits(requestDto.getCredits());
        existingCourse.setMaxCapacity(requestDto.getMaxCapacity());

        Course updatedCourse = courseRepository.save(existingCourse);
        log.info("Course updated successfully with ID: {}", updatedCourse.getId());
        return mapToResponseDto(updatedCourse);
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        log.info("Deleting course with ID: {}", id);

        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course", "id", id);
        }

        // Check if there are active enrollments
        long activeEnrollments = enrollmentRepository.countActiveEnrollmentsByCourseId(id);
        if (activeEnrollments > 0) {
            throw new BadRequestException(
                "Cannot delete course with " + activeEnrollments +
                " active enrollment(s). Please remove all students first."
            );
        }

        courseRepository.deleteById(id);
        log.info("Course with ID {} deleted successfully", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> searchCourses(String keyword) {
        return courseRepository.searchCourses(keyword)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getCoursesWithAvailableSeats() {
        return courseRepository.findCoursesWithAvailableSeats()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────
    // MAPPER: Course Entity → CourseResponseDto
    // ─────────────────────────────────────────────────────────
    private CourseResponseDto mapToResponseDto(Course course) {
        // Count how many students are actively enrolled in this course
        int currentEnrollments = (int) enrollmentRepository
                .countActiveEnrollmentsByCourseId(course.getId());

        return CourseResponseDto.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .name(course.getName())
                .description(course.getDescription())
                .credits(course.getCredits())
                .maxCapacity(course.getMaxCapacity())
                .currentEnrollments(currentEnrollments)
                .availableSeats(course.getMaxCapacity() - currentEnrollments)  // Computed!
                .build();
    }
}
