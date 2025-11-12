package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysML v2 未知AST节点
 * 用于处理未明确定义的节点
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMLUnknownNode extends SysMLAST {

    private String nodeType = "Unknown";

    public SysMLUnknownNode() {
        super(new SourceLocation(0, 0));
    }

    public SysMLUnknownNode(SourceLocation sourceLocation) {
        super(sourceLocation);
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        // 未知节点不做处理
        return null;
    }
}