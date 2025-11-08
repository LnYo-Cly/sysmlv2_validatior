package com.sysmlvalidator.error;

import lombok.Getter;

/**
 * 自定义验证异常类，用于在SysML v2验证过程中抛出详细的错误信息
 * 使用Lombok简化getter方法
 *
 * @author SysML Validator Team
 * @version 1.0.0
 */
@Getter
public class ValidationException extends Exception {

    private final int lineNumber;
    private final int columnNumber;
    private final String errorCode;
    private final ErrorSeverity severity;

    /**
     * 构造函数 - 使用默认错误严重程度
     */
    public ValidationException(String message, int lineNumber, int columnNumber, String errorCode) {
        this(message, lineNumber, columnNumber, errorCode, ErrorSeverity.ERROR);
    }

    /**
     * 构造函数 - 仅包含消息和位置信息
     */
    public ValidationException(String message, int lineNumber, int columnNumber) {
        this(message, lineNumber, columnNumber, "VALIDATION_ERROR", ErrorSeverity.ERROR);
    }

    /**
     * 构造函数 - 包含所有参数
     */
    public ValidationException(String message, int lineNumber, int columnNumber,
                              String errorCode, ErrorSeverity severity) {
        super(message);
        this.lineNumber = lineNumber;
        this.columnNumber = columnNumber;
        this.errorCode = errorCode;
        this.severity = severity;
    }

    /**
     * 构造函数 - 仅包含消息和异常
     */
    public ValidationException(String message, Throwable cause) {
        this(message, 0, 0, "VALIDATION_EXCEPTION", ErrorSeverity.ERROR);
        this.initCause(cause);
    }

    /**
     * 获取格式化的错误信息
     */
    public String getFormattedMessage() {
        return String.format("[%s] Line %d:%d - %s (%s)",
                           severity.toString(),
                           lineNumber,
                           columnNumber,
                           getMessage(),
                           errorCode);
    }

    @Override
    public String toString() {
        return getFormattedMessage();
    }
}