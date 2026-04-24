package com.sms.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 🎁 ApiResponse — A consistent wrapper for ALL API responses.
 *
 * Instead of returning raw data or raw errors, every endpoint returns
 * this wrapper. This makes life easy for frontend developers — they
 * always know what to expect.
 *
 * SUCCESS example:
 * {
 *   "success": true,
 *   "message": "Student created successfully",
 *   "data": { "id": 1, "firstName": "Ali", ... },
 *   "timestamp": "2024-01-15T10:30:00"
 * }
 *
 * ERROR example:
 * {
 *   "success": false,
 *   "message": "Student not found with id: 99",
 *   "data": null,
 *   "timestamp": "2024-01-15T10:30:00"
 * }
 *
 * @JsonInclude(NON_NULL) → fields with null value won't appear in JSON.
 *   So if there's no "data", the "data" key won't show up at all.
 *
 * Generic type <T> → data can be any type:
 *   ApiResponse<StudentResponseDto>    → single student
 *   ApiResponse<List<StudentResponseDto>> → list of students
 *   ApiResponse<Void>                  → no data (for deletes)
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    // ---- Static factory methods for clean usage ----

    /**
     * Use this for successful operations WITH data.
     * Example: ApiResponse.success("Student found", student)
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Use this for successful operations WITHOUT data (like DELETE).
     * Example: ApiResponse.success("Student deleted successfully")
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    /**
     * Use this for error responses.
     * Example: ApiResponse.error("Student not found")
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
