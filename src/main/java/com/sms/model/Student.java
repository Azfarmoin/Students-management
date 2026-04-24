package com.sms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 📦 ENTITY = A Java class that maps to a database TABLE.
 *
 * This class maps to a table called "students" in MySQL.
 * Each field in this class = a column in the table.
 *
 * Lombok annotations used:
 *  @Data           → auto-generates getters, setters, toString, equals, hashCode
 *  @NoArgsConstructor → generates Student() constructor with no args (required by JPA)
 *  @AllArgsConstructor → generates Student(id, name, ...) constructor
 *  @Builder        → lets you do: Student.builder().name("Ali").build()
 */
@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    /**
     * PRIMARY KEY — every entity needs one.
     * @GeneratedValue(strategy = IDENTITY) means MySQL auto-increments the ID.
     * You never set this manually; the database handles it.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column constraints are enforced by the database.
     * nullable = false → NOT NULL constraint in SQL
     * length = 100 → VARCHAR(100) in SQL
     */
    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    /**
     * unique = true → UNIQUE constraint in SQL
     * No two students can have the same email.
     */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(length = 20)
    private String phone;

    @Column(length = 500)
    private String address;

    /**
     * ONE Student has MANY Enrollments.
     *
     * mappedBy = "student" → tells JPA that the "student" field in Enrollment
     *   owns this relationship (Enrollment has the FK column).
     *
     * CascadeType.ALL → if you delete a Student, all their Enrollments are deleted too.
     *
     * FetchType.LAZY → enrollments are NOT loaded from DB until you explicitly access them.
     *   This is a performance best practice — don't load data you don't need.
     *
     * orphanRemoval = true → if you remove an enrollment from this list, it's deleted from DB.
     */
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, 
               fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude  // Prevents infinite loop when printing (Student → Enrollment → Student)
    @EqualsAndHashCode.Exclude
    private List<Enrollment> enrollments = new ArrayList<>();
}
