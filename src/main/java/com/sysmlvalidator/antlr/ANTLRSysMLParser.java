package com.sysmlvalidator.antlr;

import lombok.extern.slf4j.Slf4j;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.List;
import com.sysmlvalidator.ast.SysMLAST;

/**
 * 基于ANTLR的SysML v2解析器
 * 使用HAMR项目的语法文件实现完整的SysML v2支持
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class ANTLRSysMLParser {

    private final String sourceName;

    public ANTLRSysMLParser(String sourceName) {
        this.sourceName = sourceName;
    }

    /**
     * 解析SysML v2内容
     */
    public ParseResult parseContent(String content) {
        log.info("开始使用ANTLR解析SysML v2内容，长度: {} 字符", content.length());

        long startTime = System.currentTimeMillis();
        List<ValidationError> errors = new java.util.ArrayList<>();
        List<ValidationWarning> warnings = new java.util.ArrayList<>();

        try {
            // 1. 创建字符流
            CharStream input = CharStreams.fromString(content);

            // 2. 创建词法分析器
            SysMLv2Lexer lexer = new SysMLv2Lexer(input);
            lexer.removeErrorListeners();

            // 3. 创建token流
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            // 4. 创建语法分析器
            SysMLv2Parser parser = new SysMLv2Parser(tokens);
            parser.removeErrorListeners();

            // 5. 创建错误收集器
            SimpleErrorCollector errorCollector = new SimpleErrorCollector(errors, warnings);
            lexer.addErrorListener(errorCollector);
            parser.addErrorListener(errorCollector);

            // 6. 开始解析
            ParseTree tree = parser.entryRuleRootNamespace();

            // 7. 如果没有语法错误，构建AST
            SysMLAST ast = null;
            if (errors.isEmpty()) {
                try {
                    SimpleASTBuilder astBuilder = new SimpleASTBuilder();
                    ast = astBuilder.visit(tree);

                    log.debug("ANTLR AST构建成功");

                } catch (Exception e) {
                    log.warn("AST构建失败: {}", e.getMessage());
                    // 不阻止解析，只是跳过AST构建
                }
            }

            long parseTime = System.currentTimeMillis() - startTime;
            log.info("ANTLR解析完成，耗时: {}ms，发现 {} 个错误", parseTime, errors.size());

            return new ParseResult(ast, errors, warnings, parseTime);

        } catch (Exception e) {
            log.error("ANTLR解析过程中发生异常", e);
            errors.add(new ValidationError(0, 0, "解析器内部错误: " + e.getMessage()));
            return ParseResult.error(errors);
        }
    }

    /**
     * 解析结果类
     */
    public static class ParseResult {
        private final SysMLAST ast;
        private final List<ValidationError> errors;
        private final List<ValidationWarning> warnings;
        private final long parseTimeMs;
        private final boolean success;

        public ParseResult(SysMLAST ast, List<ValidationError> errors,
                          List<ValidationWarning> warnings, long parseTimeMs) {
            this.ast = ast;
            this.errors = errors;
            this.warnings = warnings;
            this.parseTimeMs = parseTimeMs;
            this.success = errors.isEmpty();
        }

        public static ParseResult error(List<ValidationError> errors) {
            return new ParseResult(null, errors, List.of(), 0);
        }

        // Getters
        public SysMLAST getAst() { return ast; }
        public List<ValidationError> getErrors() { return errors; }
        public List<ValidationWarning> getWarnings() { return warnings; }
        public long getParseTimeMs() { return parseTimeMs; }
        public boolean isSuccess() { return success; }
        public boolean hasAst() { return ast != null; }
    }
}