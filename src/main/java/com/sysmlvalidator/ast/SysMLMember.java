package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysML v2 成员基类
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class SysMLMember extends SysMLAST {

    public SysMLMember(SourceLocation sourceLocation) {
        super(sourceLocation);
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitMember(this);
    }
}