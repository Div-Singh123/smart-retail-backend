package com.infy.project.smart_retail.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class APIResponse<T> {

    private boolean success;
    private String code;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    private APIResponse(boolean success, String code, String message, T data) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static <T> APIResponse<T> success(String code, T data, String message) {
        return new APIResponse<>(true, code, message, data);
    }

    public static <T> APIResponse<T> success(String code, T data) {
        return new APIResponse<>(true, code, "Request successful", data);
    }

    public static <T> APIResponse<T> successMessage(String code, String message) {
        return new APIResponse<>(true, code, message, null);
    }

    public static <T> APIResponse<T> failure(String code, String message) {
        return new APIResponse<>(false, code, message, null);
    }
}
