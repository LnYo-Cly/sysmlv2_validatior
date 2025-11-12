package com.sysmlvalidator.antlr;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * SysML v2 验证警告
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@AllArgsConstructor
public class ValidationWarning {

    private int lineNumber;
    private int columnNumber;
    private String message;
    private String category;
    private String suggestion;

    public ValidationWarning(int lineNumber, int columnNumber, String message) {
        this(lineNumber, columnNumber, message, "GENERAL", null);
    }

    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("警告: ").append(message);
        if (suggestion != null && !suggestion.trim().isEmpty()) {
            sb.append(" - 建议: ").append(suggestion);
        }
        return sb.toString();
    }
}