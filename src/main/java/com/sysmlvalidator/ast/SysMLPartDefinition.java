package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * SysML v2 Part定义AST节点
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMLPartDefinition extends SysMLDefinition {

    private final List<SysMLMember> members = new ArrayList<>();

    public SysMLPartDefinition(String name, boolean isAbstract, SourceLocation sourceLocation) {
        super(name, isAbstract, sourceLocation);
    }

    public void addMember(SysMLMember member) {
        if (member != null) {
            members.add(member);
        }
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitPartDefinition(this);
    }
}