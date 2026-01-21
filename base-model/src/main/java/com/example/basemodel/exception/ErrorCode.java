package com.example.basemodel.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INTERNAL_ERROR("ERR-500", HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error"),
    BAD_REQUEST("ERR-400", HttpStatus.BAD_REQUEST, "Bad request"),
    UNAUTHORIZED("ERR-401", HttpStatus.UNAUTHORIZED, "Unauthorized"),
    FORBIDDEN("ERR-403", HttpStatus.FORBIDDEN, "Forbidden"),
    NOT_FOUND("ERR-404", HttpStatus.NOT_FOUND, "Resource not found"),
    TOKEN_INVALID("ERR-401-TOKEN", HttpStatus.UNAUTHORIZED, "Invalid token"),
    TOKEN_EXPIRED("ERR-401-EXPIRED", HttpStatus.UNAUTHORIZED, "Token expired"),
    PERMISSION_DENIED("ERR-403-PERM", HttpStatus.FORBIDDEN, "Permission denied");

    private final String code;
    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(String code, HttpStatus status, String defaultMessage) {
        this.code = code;
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}

