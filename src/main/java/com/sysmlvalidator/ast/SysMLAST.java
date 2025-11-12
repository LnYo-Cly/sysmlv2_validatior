package com.sysmlvalidator.ast;

import lombok.Data;

/**
 * SysML v2 AST基类
 * 所有AST节点的父类
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
public abstract class SysMLAST {

    private SourceLocation sourceLocation;

    public SysMLAST(SourceLocation sourceLocation) {
        this.sourceLocation = sourceLocation;
    }

    /**
     * 接受访问者模式
     */
    public abstract <T> T accept(SysMLASTVisitor<T> visitor);

    /**
     * 获取节点类型名称
     */
    public String getNodeType() {
        return this.getClass().getSimpleName();
    }
}