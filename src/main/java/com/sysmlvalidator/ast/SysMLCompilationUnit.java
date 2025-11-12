package com.sysmlvalidator.ast;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * SysML v2 编译单元AST节点
 * 代表一个完整的SysML文件
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysMLCompilationUnit extends SysMLAST {

    private SysMLPackage packageDeclaration;

    // 为了兼容性，添加getter/setter
    public SysMLPackage getPackage() {
        return packageDeclaration;
    }

    public void setPackage(SysMLPackage pkg) {
        this.packageDeclaration = pkg;
    }
    private final List<SysMLImport> imports = new ArrayList<>();
    private final List<SysMLDefinition> definitions = new ArrayList<>();

    public SysMLCompilationUnit(SourceLocation sourceLocation) {
        super(sourceLocation);
    }

    public void addImport(SysMLImport importDecl) {
        if (importDecl != null) {
            imports.add(importDecl);
        }
    }

    public void addDefinition(SysMLDefinition definition) {
        if (definition != null) {
            definitions.add(definition);
        }
    }

    @Override
    public <T> T accept(SysMLASTVisitor<T> visitor) {
        return visitor.visitCompilationUnit(this);
    }
}