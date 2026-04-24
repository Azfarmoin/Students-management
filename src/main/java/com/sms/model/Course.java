package com.sms.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 📦 Course Entity — maps to the "courses" table in MySQL.
 *
 * Represents a university course that students can enroll in.
 * Examples: "Mathematics 101", "Computer Science 201"
 *
 * Database Table: courses
 * +-----------+------------------+------+--------+-------------+
 * | id (PK)   | course_code (UQ) | name | credits| description |
 * +-----------+------------------+------+--------+-------------+
 */
@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Course code like "CS101", "MATH201" — must be unique.
     */
    @Column(nullable = false, unique = true, length = 20)
    private String courseCode;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 1000)
    private String description;

    /**
     * Credit hours for the course (e.g., 3 credits)
     */
    @Column(nullable = false)
    private Integer credits;

    /**
     * Max students allowed in this course.
     * Business logic in Service will check this before enrolling.
     */
    @Column(nullable = false)
    private Integer maxCapacity;

    /**
     * ONE Course has MANY Enrollments.
     * Same pattern as Student — Course is the "parent" side.
     */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, 
               fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Enrollment> enrollments = new ArrayList<>();
}
