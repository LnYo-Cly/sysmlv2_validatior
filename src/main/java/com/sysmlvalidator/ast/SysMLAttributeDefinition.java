package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysML v2 Attribute定义AST节点
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMLAttributeDefinition extends SysMLDefinition {

    public SysMLAttributeDefinition(String name, boolean isAbstract, SourceLocation sourceLocation) {
        super(name, isAbstract, sourceLocation);
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitAttributeDefinition(this);
    }
}