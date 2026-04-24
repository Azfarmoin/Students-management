package com.sms.repository;

import com.sms.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 🗄️ CourseRepository — Data access layer for Course.
 *
 * Extends JpaRepository<Course, Long>:
 *   - Course = the entity type
 *   - Long = the type of the primary key (id field)
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /** Find a course by its unique code like "CS101" */
    Optional<Course> findByCourseCode(String courseCode);

    /** Check if a course code is already taken */
    boolean existsByCourseCode(String courseCode);

    /**
     * Find courses with available seats.
     * Uses a subquery to count active enrollments and compare to maxCapacity.
     *
     * Equivalent SQL:
     *   SELECT c.* FROM courses c
     *   WHERE (SELECT COUNT(*) FROM enrollments e
     *          WHERE e.course_id = c.id AND e.status = 'ACTIVE')
     *         < c.max_capacity
     */
    @Query("SELECT c FROM Course c WHERE " +
           "(SELECT COUNT(e) FROM Enrollment e WHERE e.course = c AND e.status = 'ACTIVE') " +
           "< c.maxCapacity")
    List<Course> findCoursesWithAvailableSeats();

    /**
     * Search courses by name or code (case-insensitive).
     */
    @Query("SELECT c FROM Course c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Course> searchCourses(@Param("keyword") String keyword);
}
