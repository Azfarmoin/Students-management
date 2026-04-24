package com.sms.exception;

/**
 * 💥 Thrown when a requested resource (Student, Course, Enrollment) does not exist.
 * Maps to HTTP 404 Not Found in the GlobalExceptionHandler.
 *
 * Usage examples:
 *   throw new ResourceNotFoundException("Student", "id", 5L);
 *   // Message: "Student not found with id: '5'"
 *
 *   throw new ResourceNotFoundException("Course", "courseCode", "CS101");
 *   // Message: "Course not found with courseCode: 'CS101'"
 */
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = "";
        this.fieldName = "";
        this.fieldValue = "";
    }

    public String getResourceName() { return resourceName; }
    public String getFieldName() { return fieldName; }
    public Object getFieldValue() { return fieldValue; }
}
