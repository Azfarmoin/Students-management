package com.sms.service;

import com.sms.dto.request.EnrollmentRequestDto;
import com.sms.dto.response.EnrollmentResponseDto;

import java.util.List;

/**
 * 📋 EnrollmentService Interface — contract for enrollment operations.
 */
public interface EnrollmentService {

    EnrollmentResponseDto enrollStudent(EnrollmentRequestDto requestDto);

    List<EnrollmentResponseDto> getAllEnrollments();

    EnrollmentResponseDto getEnrollmentById(Long id);

    List<EnrollmentResponseDto> getEnrollmentsByStudent(Long studentId);

    List<EnrollmentResponseDto> getEnrollmentsByCourse(Long courseId);

    EnrollmentResponseDto dropEnrollment(Long enrollmentId);

    EnrollmentResponseDto updateGrade(Long enrollmentId, String grade);
}
