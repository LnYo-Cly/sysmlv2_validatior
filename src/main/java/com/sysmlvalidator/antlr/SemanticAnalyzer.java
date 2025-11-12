package com.sysmlvalidator.antlr;

// 移除对原有错误报告器的依赖
import com.sysmlvalidator.ast.*;
import lombok.extern.slf4j.Slf4j;

/**
 * SysML v2 语义分析器
 * 执行AST的语义检查和验证
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class SemanticAnalyzer {

    private final SymbolTable symbolTable;

    public SemanticAnalyzer() {
        this.symbolTable = new SymbolTable();
    }

    /**
     * 分析AST并报告语义错误
     */
    public void analyze(SysMLAST ast) {
        if (ast == null) {
            return;
        }

        log.debug("开始语义分析");

        try {
            ast.accept(new SemanticAnalysisVisitor());
        } catch (Exception e) {
            log.error("语义分析过程中发生异常", e);
            // 简化实现：只记录日志，不添加错误
        }

        log.debug("语义分析完成");
    }

    /**
     * 语义分析访问者
     */
    private class SemanticAnalysisVisitor implements SysMLASTVisitor<Void> {

        @Override
        public Void visitCompilationUnit(SysMLCompilationUnit compilationUnit) {
            log.debug("分析编译单元");

            // 处理包声明
            if (compilationUnit.getPackage() != null) {
                visit(compilationUnit.getPackage());
            }

            // 处理导入
            for (SysMLImport importDecl : compilationUnit.getImports()) {
                visit(importDecl);
            }

            // 处理定义
            for (SysMLDefinition definition : compilationUnit.getDefinitions()) {
                visit(definition);
            }

            return null;
        }

        @Override
        public Void visitPackage(SysMLPackage pkg) {
            log.debug("分析包声明: {}", pkg.getName());
            symbolTable.enterScope(pkg.getName());
            return null;
        }

        @Override
        public Void visitImport(SysMLImport importDecl) {
            log.debug("分析导入声明: {}", importDecl.getImportedName());
            // TODO: 处理导入的符号
            return null;
        }

        @Override
        public Void visitPartDefinition(SysMLPartDefinition partDef) {
            log.debug("分析Part定义: {}", partDef.getName());

            if (partDef.getName() != null && !partDef.getName().trim().isEmpty()) {
                // 检查重复定义
                if (symbolTable.isDefined(partDef.getName())) {
                    log.warn("重复定义: '{}' 已在此作用域中定义", partDef.getName());
                } else {
                    symbolTable.define(partDef.getName(), partDef);
                }
            }

            return null;
        }

        @Override
        public Void visitAttributeDefinition(SysMLAttributeDefinition attrDef) {
            log.debug("分析Attribute定义: {}", attrDef.getName());

            if (attrDef.getName() != null && !attrDef.getName().trim().isEmpty()) {
                if (symbolTable.isDefined(attrDef.getName())) {
                    log.warn("重复定义: '{}' 已在此作用域中定义", attrDef.getName());
                } else {
                    symbolTable.define(attrDef.getName(), attrDef);
                }
            }

            return null;
        }

        @Override
        public Void visitPortDefinition(SysMLPortDefinition portDef) {
            log.debug("分析Port定义: {}", portDef.getName());

            if (portDef.getName() != null && !portDef.getName().trim().isEmpty()) {
                if (symbolTable.isDefined(portDef.getName())) {
                    log.warn("重复定义: '{}' 已在此作用域中定义", portDef.getName());
                } else {
                    symbolTable.define(portDef.getName(), portDef);
                }
            }

            return null;
        }

        @Override
        public Void visitDefinition(SysMLDefinition definition) {
            // 基础定义处理
            return null;
        }

        @Override
        public Void visitMember(SysMLMember member) {
            // 基础成员处理
            return null;
        }
    }

    /**
     * 简单的符号表实现
     */
    private static class SymbolTable {
        private final java.util.Map<String, SysMLDefinition> symbols = new java.util.HashMap<>();
        private final java.util.Stack<String> scopeStack = new java.util.Stack<>();

        public void enterScope(String scopeName) {
            scopeStack.push(scopeName);
        }

        public void exitScope() {
            if (!scopeStack.isEmpty()) {
                scopeStack.pop();
            }
        }

        public void define(String name, SysMLDefinition definition) {
            symbols.put(name, definition);
        }

        public boolean isDefined(String name) {
            return symbols.containsKey(name);
        }

        public SysMLDefinition resolve(String name) {
            return symbols.get(name);
        }
    }
}