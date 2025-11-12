package com.sysmlvalidator.antlr;

import com.sysmlvalidator.ast.*;
import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.ParserRuleContext;

/**
 * 简化的SysML v2 AST构建器
 * 专注于基本解析能力，避免复杂的语法结构处理
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class SimpleASTBuilder extends SysMLv2BaseVisitor<SysMLAST> {

    public SimpleASTBuilder() {
        // 简化构造函数
    }

    @Override
    public SysMLAST visitEntryRuleRootNamespace(SysMLv2Parser.EntryRuleRootNamespaceContext ctx) {
        log.debug("构建简化编译单元AST");

        SysMLCompilationUnit compilationUnit = new SysMLCompilationUnit(
            getSourceLocation(ctx)
        );

        // 简化处理：只创建基本的AST结构
        return compilationUnit;
    }

    @Override
    public SysMLAST visitRuleRootNamespace(SysMLv2Parser.RuleRootNamespaceContext ctx) {
        log.debug("构建简化根命名空间AST");

        SysMLCompilationUnit compilationUnit = new SysMLCompilationUnit(
            getSourceLocation(ctx)
        );

        // 简化处理：只创建基本的AST结构
        return compilationUnit;
    }

    @Override
    public SysMLAST visitRulePackage(SysMLv2Parser.RulePackageContext ctx) {
        log.debug("构建简化包声明AST");

        String packageName = ctx.getText(); // 简化：直接使用文本
        return new SysMLPackage(packageName, getSourceLocation(ctx));
    }

    @Override
    public SysMLAST visitRulePartDefinition(SysMLv2Parser.RulePartDefinitionContext ctx) {
        log.debug("构建简化Part定义AST");

        String name = "Part_" + System.currentTimeMillis(); // 临时名称
        boolean isAbstract = ctx.getText().contains("abstract");

        SysMLPartDefinition partDef = new SysMLPartDefinition(
            name, isAbstract, getSourceLocation(ctx)
        );

        return partDef;
    }

    @Override
    public SysMLAST visitRuleAttributeDefinition(SysMLv2Parser.RuleAttributeDefinitionContext ctx) {
        log.debug("构建简化Attribute定义AST");

        String name = "Attribute_" + System.currentTimeMillis(); // 临时名称
        boolean isAbstract = ctx.getText().contains("abstract");

        SysMLAttributeDefinition attrDef = new SysMLAttributeDefinition(
            name, isAbstract, getSourceLocation(ctx)
        );

        return attrDef;
    }

    @Override
    public SysMLAST visitRulePortDefinition(SysMLv2Parser.RulePortDefinitionContext ctx) {
        log.debug("构建简化Port定义AST");

        String name = "Port_" + System.currentTimeMillis(); // 临时名称
        boolean isAbstract = ctx.getText().contains("abstract");

        SysMLPortDefinition portDef = new SysMLPortDefinition(
            name, isAbstract, getSourceLocation(ctx)
        );

        return portDef;
    }

    @Override
    public SysMLAST visitRuleImport(SysMLv2Parser.RuleImportContext ctx) {
        log.debug("构建简化导入声明AST");

        String importedName = ctx.getText(); // 简化实现
        return new SysMLImport(importedName, getSourceLocation(ctx));
    }

    /**
     * 获取源位置信息
     */
    private SourceLocation getSourceLocation(ParserRuleContext ctx) {
        return new SourceLocation(
            ctx.getStart().getLine(),
            ctx.getStart().getCharPositionInLine(),
            ctx.getStop().getLine(),
            ctx.getStop().getCharPositionInLine() + ctx.getStop().getText().length()
        );
    }

    // 默认访问方法 - 处理未覆盖的规则
    @Override
    protected SysMLAST defaultResult() {
        return new SysMLUnknownNode();
    }
}