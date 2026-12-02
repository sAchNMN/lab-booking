package com.lab.common.exception;

import lombok.Getter;

/**
 * 业务异常。被全局异常处理器捕获后转成 Result.fail(...)，
 * 不打印堆栈，避免业务提示污染日志。
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    public BusinessException(String message) {
        this(500, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static BusinessException of(String message) {
        return new BusinessException(message);
    }
}
