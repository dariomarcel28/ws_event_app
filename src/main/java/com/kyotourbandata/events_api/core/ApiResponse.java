package com.kyotourbandata.events_api.core;

public record ApiResponse<T>(boolean success, String message, T data,
                             ErrorInfo error) {

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return ok(data, "OK");
    }

    public static <T> ApiResponse<T> fail(String message, ErrorInfo error) {
        return new ApiResponse<>(false, message, null, error);
    }
}
