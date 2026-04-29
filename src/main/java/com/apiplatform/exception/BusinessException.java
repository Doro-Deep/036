package com.apiplatform.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务异常类
 * 用于处理业务逻辑中的异常情况
 * 
 * @author API Platform Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误消息
     */
    private String message;

    public BusinessException() {
        super();
    }

    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 抛出业务异常
     */
    public static void throwException(String message) {
        throw new BusinessException(message);
    }

    /**
     * 抛出业务异常
     */
    public static void throwException(Integer code, String message) {
        throw new BusinessException(code, message);
    }

    /**
     * 如果条件为true，抛出业务异常
     */
    public static void throwIfTrue(boolean condition, String message) {
        if (condition) {
            throwException(message);
        }
    }

    /**
     * 如果条件为false，抛出业务异常
     */
    public static void throwIfFalse(boolean condition, String message) {
        if (!condition) {
            throwException(message);
        }
    }

    /**
     * 如果对象为空，抛出业务异常
     */
    public static void throwIfNull(Object obj, String message) {
        if (obj == null) {
            throwException(message);
        }
    }

    /**
     * 如果字符串为空，抛出业务异常
     */
    public static void throwIfBlank(String str, String message) {
        if (str == null || str.trim().isEmpty()) {
            throwException(message);
        }
    }
}
