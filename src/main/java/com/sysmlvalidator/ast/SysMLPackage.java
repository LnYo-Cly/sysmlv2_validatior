package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysML v2 包声明AST节点
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMLPackage extends SysMLAST {

    private String name;

    public SysMLPackage(String name, SourceLocation sourceLocation) {
        super(sourceLocation);
        this.name = name;
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitPackage(this);
    }
}