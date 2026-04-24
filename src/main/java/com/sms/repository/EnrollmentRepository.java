package com.sms.repository;

import com.sms.model.Enrollment;
import com.sms.model.Enrollment.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 🗄️ EnrollmentRepository — Data access layer for Enrollment.
 */
@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    /** Get all enrollments for a specific student */
    List<Enrollment> findByStudentId(Long studentId);

    /** Get all enrollments for a specific course */
    List<Enrollment> findByCourseId(Long courseId);

    /** Get all enrollments for a student with a specific status */
    List<Enrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    /**
     * Check if a specific student-course pair already exists.
     * Used to prevent duplicate enrollments.
     */
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    /**
     * Find the enrollment for a specific student-course pair.
     * Used to get details of an existing enrollment.
     */
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    /**
     * Count how many ACTIVE students are in a course.
     * Used to check if a course has reached capacity before enrolling.
     */
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId AND e.status = 'ACTIVE'")
    long countActiveEnrollmentsByCourseId(@Param("courseId") Long courseId);

    /** Get active enrollments for a student (courses they're currently in) */
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.status = 'ACTIVE'")
    List<Enrollment> findActiveEnrollmentsByStudentId(@Param("studentId") Long studentId);
}
