package com.resumeanalyzer.api;

public record ApiError(ErrorBody error) {
    public static ApiError of(String code, String message) {
        return new ApiError(new ErrorBody(code, message, null));
    }

    public static ApiError of(String code, String message, Object details) {
        return new ApiError(new ErrorBody(code, message, details));
    }

    public record ErrorBody(String code, String message, Object details) {
    }
}

