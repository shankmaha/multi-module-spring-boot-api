package com.example.common.exception;

import lombok.Getter;

@Getter  // Keep this for other projects
public class BusinessException extends RuntimeException {

    private final String errorCode;

    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
    }

    public BusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public BusinessException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    // Manual getter as backup (if Lombok fails)
    public String getErrorCode() {
        return errorCode;
    }
}