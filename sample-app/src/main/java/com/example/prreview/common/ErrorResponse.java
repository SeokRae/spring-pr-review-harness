package com.example.prreview.common;

public record ErrorResponse(String code, String message) {

    public static ErrorResponse of(BusinessException e) {
        return new ErrorResponse(e.getCode(), e.getMessage());
    }
}
