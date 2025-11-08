package com.sysmlvalidator.parser;

import com.sysmlvalidator.error.ErrorReporter;
import org.antlr.v4.runtime.*;

/**
 * 自定义SysML v2错误监听器
 * 负责收集和格式化语法错误信息
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
public class SysMLErrorListener extends BaseErrorListener {

    private final ErrorReporter errorReporter;
    private final String errorType;

    public SysMLErrorListener(ErrorReporter errorReporter, String errorType) {
        this.errorReporter = errorReporter;
        this.errorType = errorType;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                           Object offendingSymbol,
                           int line,
                           int charPositionInLine,
                           String msg,
                           RecognitionException e) {

        // 提取错误符号的文本
        String offendingText = "";
        if (offendingSymbol instanceof Token) {
            offendingText = ((Token) offendingSymbol).getText();
        }

        // 格式化错误消息
        String formattedMessage = formatErrorMessage(msg, offendingText, line, charPositionInLine);

        // 根据错误类型添加错误或警告
        if (errorType.startsWith("LEXER")) {
            errorReporter.addError(formattedMessage, line, charPositionInLine, "LEXICAL_ERROR");
        } else if (errorType.startsWith("PARSER")) {
            errorReporter.addError(formattedMessage, line, charPositionInLine, "SYNTAX_ERROR");
        } else {
            errorReporter.addError(formattedMessage, line, charPositionInLine, errorType);
        }
    }

    /**
     * 格式化错误消息，提供更友好的描述
     */
    private String formatErrorMessage(String originalMessage, String offendingText, int line, int column) {
        String message = originalMessage;

        // 常见错误的友好描述
        if (message.contains("extraneous input")) {
            return String.format("语法错误: 第%d行第%d列处有额外的输入 '%s'，可能是多余的符号", line, column, offendingText);
        }

        if (message.contains("mismatched input")) {
            if (message.contains("expecting")) {
                String expected = extractExpectedToken(message);
                return String.format("语法错误: 第%d行第%d列处 '%s' 不符合预期，期望的是 '%s'", line, column, offendingText, expected);
            } else {
                return String.format("语法错误: 第%d行第%d列处 '%s' 不是有效的语法元素", line, column, offendingText);
            }
        }

        if (message.contains("no viable alternative")) {
            return String.format("语法错误: 第%d行第%d列处 '%s' 在当前上下文中不是有效的语法", line, column, offendingText);
        }

        if (message.contains("missing")) {
            String missing = extractMissingToken(message);
            return String.format("语法错误: 第%d行第%d列处缺少 '%s'", line, column, missing);
        }

        if (message.contains("token recognition error")) {
            if (offendingText != null && offendingText.length() == 1) {
                char c = offendingText.charAt(0);
                if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                    return String.format("字符错误: 第%d行第%d列处包含无效字符 '%s' (Unicode: U+%04X)", line, column, offendingText, (int) c);
                }
            }
            return String.format("词法错误: 第%d行第%d列处无法识别的符号 '%s'", line, column, offendingText);
        }

        // 默认格式化
        return String.format("%s (第%d行第%d列): %s", errorType, line, column, message);
    }

    /**
     * 从错误消息中提取期望的符号
     */
    private String extractExpectedToken(String message) {
        int expectingIndex = message.indexOf("expecting");
        if (expectingIndex != -1) {
            String afterExpecting = message.substring(expectingIndex + 9);
            int setIndex = afterExpecting.indexOf("}");
            if (setIndex != -1) {
                return afterExpecting.substring(0, setIndex).trim();
            }
            return afterExpecting.trim();
        }
        return "未知符号";
    }

    /**
     * 从错误消息中提取缺失的符号
     */
    private String extractMissingToken(String message) {
        int missingIndex = message.indexOf("missing");
        if (missingIndex != -1) {
            String afterMissing = message.substring(missingIndex + 7);
            int atIndex = afterMissing.indexOf(" at");
            if (atIndex != -1) {
                return afterMissing.substring(0, atIndex).trim();
            }
            return afterMissing.trim();
        }
        return "缺失符号";
    }
}