package com.sysmlvalidator.ast;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 源代码位置信息
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@AllArgsConstructor
public class SourceLocation {

    private int startLine;
    private int startColumn;
    private int endLine;
    private int endColumn;

    public SourceLocation(int line, int column) {
        this(line, column, line, column);
    }

    @Override
    public String toString() {
        if (startLine == endLine) {
            if (startColumn == endColumn) {
                return "第" + startLine + "行第" + startColumn + "列";
            } else {
                return "第" + startLine + "行第" + startColumn + "-" + endColumn + "列";
            }
        } else {
            return "第" + startLine + "行第" + startColumn + "列 - 第" + endLine + "行第" + endColumn + "列";
        }
    }
}