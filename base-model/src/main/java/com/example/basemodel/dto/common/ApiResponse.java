package com.example.basemodel.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final String code;
    private final String message;
    private final T data;
    private final String traceId;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
            .code("SUCCESS")
            .message("OK")
            .data(data)
            .build();
    }

    public static <T> ApiResponse<T> success(T data, String traceId) {
        return ApiResponse.<T>builder()
            .code("SUCCESS")
            .message("OK")
            .data(data)
            .traceId(traceId)
            .build();
    }

    public static ApiResponse<Void> success() {
        return ApiResponse.<Void>builder()
            .code("SUCCESS")
            .message("OK")
            .build();
    }

    public static ApiResponse<Void> success(String traceId) {
        return ApiResponse.<Void>builder()
            .code("SUCCESS")
            .message("OK")
            .traceId(traceId)
            .build();
    }

    public static ApiResponse<Void> failure(String code, String message) {
        return ApiResponse.<Void>builder()
            .code(code)
            .message(message)
            .build();
    }

    public static ApiResponse<Void> failure(String code, String message, String traceId) {
        return ApiResponse.<Void>builder()
            .code(code)
            .message(message)
            .traceId(traceId)
            .build();
    }
}
