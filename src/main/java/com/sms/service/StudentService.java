package com.sms.service;

import com.sms.dto.request.StudentRequestDto;
import com.sms.dto.response.StudentResponseDto;

import java.util.List;

/**
 * 📋 StudentService Interface — defines the contract for student operations.
 *
 * WHY use an interface?
 *  1. Decoupling: Controllers depend on the interface, not the implementation.
 *     This means you can swap implementations without changing controllers.
 *  2. Testability: In unit tests, you can mock this interface easily.
 *  3. Multiple implementations: You could have StudentServiceImpl and
 *     CachedStudentServiceImpl both implementing this — switch without changing anything.
 *
 * The @Service class (StudentServiceImpl) implements this interface.
 * Controllers @Autowire this interface — Spring injects the impl automatically.
 */
public interface StudentService {

    StudentResponseDto createStudent(StudentRequestDto requestDto);

    List<StudentResponseDto> getAllStudents();

    StudentResponseDto getStudentById(Long id);

    StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto);

    void deleteStudent(Long id);

    List<StudentResponseDto> searchStudents(String keyword);
}
