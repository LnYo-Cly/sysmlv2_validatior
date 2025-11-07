package com.sysmlvalidator.error;

/**
 * 错误严重程度枚举
 *
 * @author SysML Validator Team
 * @version 1.0.0
 */
public enum ErrorSeverity {
    /**
     * 错误 - 严重的验证错误，必须修复
     */
    ERROR("ERROR"),

    /**
     * 警告 - 潜在问题，建议修复
     */
    WARNING("WARNING"),

    /**
     * 信息 - 提示性消息
     */
    INFO("INFO");

    private final String displayName;

    ErrorSeverity(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}