package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SysML v2 导入声明AST节点
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMLImport extends SysMLAST {

    private String importedName;

    public SysMLImport(String importedName, SourceLocation sourceLocation) {
        super(sourceLocation);
        this.importedName = importedName;
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitImport(this);
    }
}