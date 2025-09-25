package com.kyotourbandata.events_api.core;

import java.util.Map;

public record ErrorInfo(
        String code,
        String message,
        Map<String, ?> details
) {
    public static ErrorInfo of(String code, String message) {
        return new ErrorInfo(code, message, null);
    }
    public static ErrorInfo of(String code, String message, Map<String, ?> details) {
        return new ErrorInfo(code, message, details);
    }
}
