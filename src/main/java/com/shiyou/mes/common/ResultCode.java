package com.shiyou.mes.common;

public enum ResultCode {
    SUCCESS(200, "success"),
    FAILED(500, "operation failed"),
    PARAM_ERROR(400, "parameter error"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    NOT_FOUND(404, "resource not found"),
    USER_AND_PASSWORD_ERROR(1001, "username or password error"),
    TOKEN_ERROR(1002, "token expired or invalid"),
    BUSINESS_ERROR(1003, "business error");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
