package com.sysmlvalidator.antlr;

import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.*;

import java.util.List;

/**
 * 简单的ANTLR错误收集器
 * 收集语法和词法错误
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class SimpleErrorCollector extends BaseErrorListener {

    private final List<ValidationError> errors;
    private final List<ValidationWarning> warnings;

    public SimpleErrorCollector(List<ValidationError> errors, List<ValidationWarning> warnings) {
        this.errors = errors;
        this.warnings = warnings;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                           Object offendingSymbol,
                           int line, int charPositionInLine,
                           String msg,
                           RecognitionException e) {

        String message = "语法错误: " + msg;

        // 如果有冒犯符号，添加详细信息
        if (offendingSymbol instanceof Token) {
            Token token = (Token) offendingSymbol;
            String tokenText = token.getText();
            message += " (在 '" + tokenText + "')";
        }

        ValidationError error = new ValidationError(line, charPositionInLine, message);
        errors.add(error);

        log.debug("ANTLR错误 - 第{}行第{}列: {}", line, charPositionInLine, msg);
    }
}