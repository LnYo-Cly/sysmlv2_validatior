package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysML v2 定义基类
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class SysMLDefinition extends SysMLAST {

    private String name;
    private boolean isAbstract;

    public SysMLDefinition(String name, boolean isAbstract, SourceLocation sourceLocation) {
        super(sourceLocation);
        this.name = name;
        this.isAbstract = isAbstract;
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitDefinition(this);
    }
}