package com.zhiyiqianmian.auth.exception;

/**
 * 业务异常 - 用于区分业务逻辑错误和系统错误
 */
public class BusinessException extends RuntimeException {
    private final int httpStatus;

    public BusinessException(String message) {
        super(message);
        this.httpStatus = 400; // 默认 400 Bad Request
    }

    public BusinessException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
