package com.sms.service;

import com.sms.dto.request.EnrollmentRequestDto;
import com.sms.dto.response.EnrollmentResponseDto;
import com.sms.exception.BadRequestException;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Course;
import com.sms.model.Enrollment;
import com.sms.model.Enrollment.EnrollmentStatus;
import com.sms.model.Student;
import com.sms.repository.CourseRepository;
import com.sms.repository.EnrollmentRepository;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 🔧 EnrollmentServiceImpl — The heart of the system.
 *
 * This service manages enrollments — the many-to-many relationship
 * between students and courses.
 *
 * KEY BUSINESS RULES enforced here:
 *  1. A student can't enroll in the same course twice.
 *  2. A course can't exceed its maxCapacity.
 *  3. A student can't re-enroll in a course they're already in.
 *  4. Grades can only be assigned to ACTIVE or COMPLETED enrollments.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    /**
     * ENROLL a student in a course.
     *
     * Business logic steps:
     *  1. Verify student exists
     *  2. Verify course exists
     *  3. Check student isn't already enrolled in this course
     *  4. Check course has available seats
     *  5. Create and save enrollment
     */
    @Override
    @Transactional
    public EnrollmentResponseDto enrollStudent(EnrollmentRequestDto requestDto) {
        log.info("Enrolling student {} in course {}", requestDto.getStudentId(), requestDto.getCourseId());

        // Step 1: Get student — throws 404 if not found
        Student student = studentRepository.findById(requestDto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", requestDto.getStudentId()));

        // Step 2: Get course — throws 404 if not found
        Course course = courseRepository.findById(requestDto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", "id", requestDto.getCourseId()));

        // Step 3: Check for duplicate enrollment
        if (enrollmentRepository.existsByStudentIdAndCourseId(
                requestDto.getStudentId(), requestDto.getCourseId())) {
            throw new DuplicateResourceException(
                "Student '" + student.getFirstName() + " " + student.getLastName() +
                "' is already enrolled in course '" + course.getCourseCode() + "'"
            );
        }

        // Step 4: Check course capacity
        long currentEnrollments = enrollmentRepository
                .countActiveEnrollmentsByCourseId(requestDto.getCourseId());

        if (currentEnrollments >= course.getMaxCapacity()) {
            throw new BadRequestException(
                "Course '" + course.getCourseCode() + "' is full (" +
                currentEnrollments + "/" + course.getMaxCapacity() + " students enrolled)"
            );
        }

        // Step 5: Create enrollment
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .enrollmentDate(LocalDateTime.now())
                .status(EnrollmentStatus.ACTIVE)
                .build();

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Enrollment created with ID: {}", savedEnrollment.getId());

        return mapToResponseDto(savedEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EnrollmentResponseDto getEnrollmentById(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", id));
        return mapToResponseDto(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getEnrollmentsByStudent(Long studentId) {
        // Verify student exists first
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", "id", studentId);
        }
        return enrollmentRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> getEnrollmentsByCourse(Long courseId) {
        // Verify course exists first
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course", "id", courseId);
        }
        return enrollmentRepository.findByCourseId(courseId)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * DROP an enrollment (change status from ACTIVE to DROPPED).
     * Note: We don't delete the record — we keep it for history.
     */
    @Override
    @Transactional
    public EnrollmentResponseDto dropEnrollment(Long enrollmentId) {
        log.info("Dropping enrollment with ID: {}", enrollmentId);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", enrollmentId));

        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new BadRequestException("Enrollment is already dropped");
        }

        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            throw new BadRequestException("Cannot drop a completed enrollment");
        }

        enrollment.setStatus(EnrollmentStatus.DROPPED);
        Enrollment updated = enrollmentRepository.save(enrollment);

        log.info("Enrollment {} dropped successfully", enrollmentId);
        return mapToResponseDto(updated);
    }

    /**
     * Assign/update a grade for an enrollment.
     * Changes status to COMPLETED when a grade is assigned.
     */
    @Override
    @Transactional
    public EnrollmentResponseDto updateGrade(Long enrollmentId, String grade) {
        log.info("Updating grade for enrollment ID: {} to {}", enrollmentId, grade);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", "id", enrollmentId));

        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new BadRequestException("Cannot assign grade to a dropped enrollment");
        }

        // Validate grade format (A, B, C, D, F or A+, B-, etc.)
        if (!grade.matches("^[A-F][+-]?$")) {
            throw new BadRequestException("Invalid grade format. Valid: A, A+, A-, B, B+, ..., F");
        }

        enrollment.setGrade(grade);
        enrollment.setStatus(EnrollmentStatus.COMPLETED);  // Auto-complete when graded
        Enrollment updated = enrollmentRepository.save(enrollment);

        log.info("Grade {} assigned to enrollment {}", grade, enrollmentId);
        return mapToResponseDto(updated);
    }

    // ─────────────────────────────────────────────────────────
    // MAPPER: Enrollment Entity → EnrollmentResponseDto
    // ─────────────────────────────────────────────────────────
    private EnrollmentResponseDto mapToResponseDto(Enrollment enrollment) {
        Student student = enrollment.getStudent();
        Course course = enrollment.getCourse();

        return EnrollmentResponseDto.builder()
                .id(enrollment.getId())
                .studentId(student.getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .courseId(course.getId())
                .courseName(course.getCourseCode() + " - " + course.getName())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .status(enrollment.getStatus())
                .grade(enrollment.getGrade())
                .build();
    }
}
