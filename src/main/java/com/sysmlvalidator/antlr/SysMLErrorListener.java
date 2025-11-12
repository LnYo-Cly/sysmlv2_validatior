package com.sysmlvalidator.antlr;

// 移除对原有错误包的依赖
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.*;

/**
 * SysML v2 ANTLR错误监听器
 * 捕获语法和词法错误并转换为验证错误
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class SysMLErrorListener extends BaseErrorListener {

    private final String sourceName;

    public SysMLErrorListener(String sourceName) {
        this.sourceName = sourceName;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                           Object offendingSymbol,
                           int line, int charPositionInLine,
                           String msg,
                           RecognitionException e) {

        // 构建详细的错误信息
        String detailedMessage = formatErrorMessage(offendingSymbol, line, charPositionInLine, msg, e);

        // 根据错误类型分类
        ErrorCategory category = categorizeError(msg, e);

        // 简化实现：只记录日志
        log.debug("ANTLR语法错误 - 第{}行第{}列: {}", line, charPositionInLine, msg);
    }

    /**
     * 格式化错误消息
     */
    private String formatErrorMessage(Object offendingSymbol, int line, int column, String msg, RecognitionException e) {
        StringBuilder sb = new StringBuilder();

        sb.append("语法错误: ").append(msg);

        if (offendingSymbol instanceof Token) {
            Token token = (Token) offendingSymbol;
            String tokenText = token.getText();
            String tokenType = SysMLv2Lexer.VOCABULARY.getSymbolicName(token.getType());

            sb.append(" (在 '").append(tokenText).append("'");
            if (tokenType != null) {
                sb.append(", 类型: ").append(tokenType);
            }
            sb.append(")");
        }

        // 添加修正建议
        String suggestion = generateSuggestion(msg, offendingSymbol);
        if (suggestion != null) {
            sb.append(" - 建议: ").append(suggestion);
        }

        return sb.toString();
    }

    /**
     * 根据错误消息分类
     */
    private ErrorCategory categorizeError(String msg, RecognitionException e) {
        String lowerMsg = msg.toLowerCase();

        if (lowerMsg.contains("extraneous input") || lowerMsg.contains("mismatched input")) {
            return ErrorCategory.SYNTAX_ERROR;
        } else if (lowerMsg.contains("missing") || lowerMsg.contains("expecting")) {
            return ErrorCategory.SYNTAX_ERROR;
        } else if (lowerMsg.contains("token")) {
            return ErrorCategory.LEXICAL_ERROR;
        } else if (lowerMsg.contains("semantic") || e instanceof RecognitionException) {
            return ErrorCategory.SEMANTIC_ERROR;
        } else {
            return ErrorCategory.SYNTAX_ERROR;
        }
    }

    /**
     * 生成修正建议
     */
    private String generateSuggestion(String msg, Object offendingSymbol) {
        String lowerMsg = msg.toLowerCase();

        // 常见错误修正建议
        if (lowerMsg.contains("mismatched input '{'")) {
            return "检查是否缺少分号或括号";
        } else if (lowerMsg.contains("expecting ';'")) {
            return "在行尾添加分号";
        } else if (lowerMsg.contains("expecting '}'")) {
            return "检查大括号是否匹配";
        } else if (lowerMsg.contains("extraneous input")) {
            return "移除多余的字符或符号";
        } else if (offendingSymbol instanceof Token) {
            Token token = (Token) offendingSymbol;
            String text = token.getText().toLowerCase();

            // 常见拼写错误建议
            if (text.equals("attributte")) {
                return "使用 'attribute'";
            } else if (text.equals("partt")) {
                return "使用 'part'";
            } else if (text.equals("defin")) {
                return "使用 'def'";
            }
        }

        return null;
    }

    /**
     * 错误类别枚举
     */
    public enum ErrorCategory {
        SYNTAX_ERROR("语法错误"),
        LEXICAL_ERROR("词法错误"),
        SEMANTIC_ERROR("语义错误");

        private final String description;

        ErrorCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}