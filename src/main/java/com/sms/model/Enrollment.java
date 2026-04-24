package com.sms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 📦 Enrollment Entity — the JOIN table between Student and Course.
 *
 * This is the "child" in both relationships.
 * It holds a foreign key to Student and a foreign key to Course.
 *
 * Database Table: enrollments
 * +----+-----------+-----------+------------------+--------+
 * | id | student_id| course_id | enrollment_date  | status |
 * +----+-----------+-----------+------------------+--------+
 * | 1  |     1     |     2     | 2024-01-15 10:00 | ACTIVE |
 * +----+-----------+-----------+------------------+--------+
 *
 * RELATIONSHIP DIAGRAM:
 *
 *   Student (1) ←── Enrollment (N) ──→ (1) Course
 *
 * One student can have many enrollments.
 * One course can have many enrollments.
 * Each enrollment connects exactly one student to one course.
 */
@Entity
@Table(
    name = "enrollments",
    // 🔑 Unique constraint: A student can only enroll in a course ONCE
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_student_course",
            columnNames = {"student_id", "course_id"}
        )
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * MANY Enrollments belong to ONE Student.
     *
     * @ManyToOne: This side "owns" the relationship.
     *   → Creates a foreign key column "student_id" in this table.
     *
     * FetchType.LAZY → Don't load Student from DB until needed.
     *   This is better for performance than EAGER.
     *
     * JoinColumn(name = "student_id") → the FK column name in SQL.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Student student;

    /**
     * MANY Enrollments belong to ONE Course.
     * Same pattern as above — creates a "course_id" FK column.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Course course;

    /**
     * When this enrollment was created.
     * Set automatically in the service layer before saving.
     */
    @Column(nullable = false)
    private LocalDateTime enrollmentDate;

    /**
     * Enrollment status — stored as a String in the DB.
     * Possible values: ACTIVE, DROPPED, COMPLETED
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    /**
     * Optional grade (assigned after course completion).
     * Null until a grade is given.
     */
    @Column(length = 5)
    private String grade;

    /**
     * Enum for enrollment status.
     * Stored as "ACTIVE", "DROPPED", "COMPLETED" in the database (not 0, 1, 2).
     * Using STRING is safer than ORDINAL — adding enum values won't break existing data.
     */
    public enum EnrollmentStatus {
        ACTIVE,     // Student is currently enrolled
        DROPPED,    // Student dropped the course
        COMPLETED   // Student finished the course
    }
}
