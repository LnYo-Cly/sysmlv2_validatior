package com.sysmlvalidator.antlr;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SysML v2 验证错误
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@AllArgsConstructor
public class ValidationError {

    private int lineNumber;
    private int columnNumber;
    private String message;
    private String category;
    private String suggestion;

    public ValidationError(int lineNumber, int columnNumber, String message) {
        this(lineNumber, columnNumber, message, "SYNTAX", null);
    }

    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("❌ 第").append(lineNumber).append("行第").append(columnNumber).append("列: ").append(message);
        if (suggestion != null && !suggestion.trim().isEmpty()) {
            sb.append(" (建议: ").append(suggestion).append(")");
        }
        return sb.toString();
    }
}