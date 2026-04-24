package com.sms.repository;

import com.sms.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 🗄️ StudentRepository — The data access layer for Student.
 *
 * By extending JpaRepository<Student, Long>, you get these methods FOR FREE:
 *   - save(student)              → INSERT or UPDATE
 *   - findById(id)               → SELECT WHERE id = ?
 *   - findAll()                  → SELECT * FROM students
 *   - deleteById(id)             → DELETE WHERE id = ?
 *   - existsById(id)             → SELECT COUNT(*) > 0 WHERE id = ?
 *   - count()                    → SELECT COUNT(*)
 *   - ... and many more!
 *
 * You can also add CUSTOM methods using Spring Data's naming conventions.
 * Spring generates the SQL automatically from the method name!
 *
 * @Repository marks this as a Spring-managed bean.
 * (Actually optional since JpaRepository is already a repository, but good practice.)
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Spring Data generates: SELECT * FROM students WHERE email = ?
     * Returns Optional so we can handle "not found" without NullPointerException.
     */
    Optional<Student> findByEmail(String email);

    /**
     * Spring Data generates: SELECT COUNT(*) > 0 FROM students WHERE email = ?
     * Useful to check if an email already exists before inserting.
     */
    boolean existsByEmail(String email);

    /**
     * Custom JPQL query (not SQL — uses Java class/field names, not table/column names).
     *
     * JPQL: "from Student s" = "FROM students s" in SQL
     * LOWER() makes it case-insensitive search.
     *
     * Example: searchStudents("ali") finds "Ali Ahmed", "ALICIA Smith", etc.
     */
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Student> searchStudents(@Param("keyword") String keyword);

    /**
     * Find students enrolled in a specific course.
     * JPQL JOIN: traverses the Student → Enrollment → Course relationship.
     */
    @Query("SELECT DISTINCT s FROM Student s " +
           "JOIN s.enrollments e " +
           "WHERE e.course.id = :courseId AND e.status = 'ACTIVE'")
    List<Student> findStudentsByCourseId(@Param("courseId") Long courseId);
}
