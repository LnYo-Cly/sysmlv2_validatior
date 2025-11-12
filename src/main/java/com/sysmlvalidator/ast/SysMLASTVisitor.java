package com.sysmlvalidator.ast;

/**
 * SysML v2 AST访问者接口
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
public interface SysMLASTVisitor<T> {

    T visitCompilationUnit(SysMLCompilationUnit compilationUnit);

    T visitPackage(SysMLPackage pkg);

    T visitImport(SysMLImport importDecl);

    T visitPartDefinition(SysMLPartDefinition partDef);

    T visitAttributeDefinition(SysMLAttributeDefinition attrDef);

    T visitPortDefinition(SysMLPortDefinition portDef);

    T visitDefinition(SysMLDefinition definition);

    T visitMember(SysMLMember member);

    // 默认方法
    default T visit(SysMLAST node) {
        return node.accept(this);
    }
}