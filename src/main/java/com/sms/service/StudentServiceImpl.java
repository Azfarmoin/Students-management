package com.sms.service;

import com.sms.dto.request.StudentRequestDto;
import com.sms.dto.response.StudentResponseDto;
import com.sms.exception.DuplicateResourceException;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Student;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 🔧 StudentServiceImpl — All business logic for students lives here.
 *
 * @Service → Spring will register this as a bean and inject it wherever needed.
 *
 * @RequiredArgsConstructor (Lombok) → generates a constructor with all `final` fields.
 *   This is the recommended way to inject dependencies in Spring.
 *   It replaces: @Autowired StudentRepository studentRepository;
 *   With: private final StudentRepository studentRepository; (injected via constructor)
 *
 * @Slf4j (Lombok) → injects a `log` field for logging.
 *
 * @Transactional → wraps methods in a database transaction.
 *   - If an exception is thrown mid-method, ALL changes are rolled back.
 *   - readOnly=true on GET methods → database can optimize for reads.
 *
 * DATA FLOW:
 *   1. Controller receives HTTP request with JSON
 *   2. Controller converts JSON to DTO (@RequestBody)
 *   3. Controller calls Service method with DTO
 *   4. Service converts DTO → Entity
 *   5. Service calls Repository to save/fetch Entity
 *   6. Service converts Entity → Response DTO
 *   7. Response DTO goes back to Controller → JSON → Client
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements StudentService {

    // Spring injects this automatically (constructor injection via @RequiredArgsConstructor)
    private final StudentRepository studentRepository;

    /**
     * CREATE a new student.
     * Steps:
     *  1. Check if email is already taken
     *  2. Convert DTO → Entity
     *  3. Save to DB
     *  4. Convert saved Entity → Response DTO
     *  5. Return
     */
    @Override
    @Transactional
    public StudentResponseDto createStudent(StudentRequestDto requestDto) {
        log.info("Creating student with email: {}", requestDto.getEmail());

        // Step 1: Check for duplicate email
        if (studentRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException(
                "Email '" + requestDto.getEmail() + "' is already registered"
            );
        }

        // Step 2: Convert DTO → Entity using Builder pattern
        Student student = Student.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .email(requestDto.getEmail())
                .dateOfBirth(requestDto.getDateOfBirth())
                .phone(requestDto.getPhone())
                .address(requestDto.getAddress())
                .build();

        // Step 3: Save to DB (Hibernate generates INSERT statement)
        Student savedStudent = studentRepository.save(student);

        log.info("Student created successfully with ID: {}", savedStudent.getId());

        // Step 4 & 5: Convert to Response DTO and return
        return mapToResponseDto(savedStudent);
    }

    /**
     * GET all students.
     * Note: readOnly = true → tells Spring/Hibernate this is a read-only transaction
     *   → database can apply optimizations like not acquiring write locks.
     */
    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getAllStudents() {
        log.info("Fetching all students");

        return studentRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                // .map(student -> mapToResponseDto(student)) // same as above
                .collect(Collectors.toList());
    }

    /**
     * GET a single student by ID.
     * If not found → throws ResourceNotFoundException → GlobalExceptionHandler → 404 response.
     */
    @Override
    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(Long id) {
        log.info("Fetching student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));

        return mapToResponseDto(student);
    }

    /**
     * UPDATE an existing student.
     * Strategy: find → update fields → save (Hibernate detects changes and issues UPDATE SQL).
     */
    @Override
    @Transactional
    public StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto) {
        log.info("Updating student with ID: {}", id);

        // Find existing student or throw 404
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));

        // If email is changing, check the new email isn't taken by another student
        if (!existingStudent.getEmail().equals(requestDto.getEmail()) &&
                studentRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateResourceException(
                "Email '" + requestDto.getEmail() + "' is already in use by another student"
            );
        }

        // Update all fields
        existingStudent.setFirstName(requestDto.getFirstName());
        existingStudent.setLastName(requestDto.getLastName());
        existingStudent.setEmail(requestDto.getEmail());
        existingStudent.setDateOfBirth(requestDto.getDateOfBirth());
        existingStudent.setPhone(requestDto.getPhone());
        existingStudent.setAddress(requestDto.getAddress());

        // Hibernate detects the changes (dirty checking) and issues an UPDATE when transaction commits
        Student updatedStudent = studentRepository.save(existingStudent);

        log.info("Student updated successfully with ID: {}", updatedStudent.getId());
        return mapToResponseDto(updatedStudent);
    }

    /**
     * DELETE a student by ID.
     * CascadeType.ALL on enrollments means all related enrollments are also deleted.
     */
    @Override
    @Transactional
    public void deleteStudent(Long id) {
        log.info("Deleting student with ID: {}", id);

        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student", "id", id);
        }

        studentRepository.deleteById(id);
        log.info("Student with ID {} deleted successfully", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> searchStudents(String keyword) {
        log.info("Searching students with keyword: {}", keyword);
        return studentRepository.searchStudents(keyword)
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────
    // MAPPER METHOD — Entity → Response DTO
    // ─────────────────────────────────────────────────────────
    /**
     * Converts a Student entity to a StudentResponseDto.
     *
     * This is a private helper used inside the service only.
     * In larger projects, you'd use a mapper library like MapStruct.
     *
     * Note: student.getEnrollments().size() works because we're inside
     *   a @Transactional method — the Hibernate session is still open,
     *   so the LAZY collection can be loaded.
     */
    private StudentResponseDto mapToResponseDto(Student student) {
        return StudentResponseDto.builder()
                .id(student.getId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .fullName(student.getFirstName() + " " + student.getLastName())  // Computed!
                .email(student.getEmail())
                .dateOfBirth(student.getDateOfBirth())
                .phone(student.getPhone())
                .address(student.getAddress())
                .totalEnrollments(student.getEnrollments().size())  // Computed!
                .build();
    }
}
