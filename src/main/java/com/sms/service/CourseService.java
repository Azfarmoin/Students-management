package com.sms.service;

import com.sms.dto.request.CourseRequestDto;
import com.sms.dto.response.CourseResponseDto;

import java.util.List;

/**
 * 📋 CourseService Interface — contract for course operations.
 */
public interface CourseService {

    CourseResponseDto createCourse(CourseRequestDto requestDto);

    List<CourseResponseDto> getAllCourses();

    CourseResponseDto getCourseById(Long id);

    CourseResponseDto getCourseByCode(String courseCode);

    CourseResponseDto updateCourse(Long id, CourseRequestDto requestDto);

    void deleteCourse(Long id);

    List<CourseResponseDto> searchCourses(String keyword);

    List<CourseResponseDto> getCoursesWithAvailableSeats();
}
