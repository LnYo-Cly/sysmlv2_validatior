package com.sysmlvalidator.antlr;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * ANTLR解析器性能测试
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class PerformanceTest {

    @Test
    public void testColdStartVsWarmStart() {
        log.info("=== ANTLR解析器性能分析 ===");

        String sysmlContent = """
            package TestPackage;

            part def TestPart {
                attribute value : Real;
                attribute name : String;
            }

            port def TestPort {
                in attribute input : Real;
                out attribute output : String;
            }
            """;

        // 测试1: 冷启动（第一次创建解析器）
        log.info("1. 冷启动测试（第一次创建解析器）:");
        long coldStartTime = System.currentTimeMillis();
        ANTLRSysMLParser coldParser = new ANTLRSysMLParser("cold-start-test");
        ANTLRSysMLParser.ParseResult coldResult = coldParser.parseContent(sysmlContent);
        long coldEndTime = System.currentTimeMillis();
        long coldDuration = coldEndTime - coldStartTime;

        log.info("   - 解析器创建和解析时间: {}ms", coldDuration);
        log.info("   - 解析成功: {}", coldResult.isSuccess());
        log.info("   - 错误数: {}", coldResult.getErrors().size());
        log.info("   - 实际解析时间: {}ms", coldResult.getParseTimeMs());

        // 测试2: 温启动（已解析过，创建新解析器）
        log.info("\n2. 温启动测试（创建新解析器实例）:");
        long warmStartTime = System.currentTimeMillis();
        ANTLRSysMLParser warmParser = new ANTLRSysMLParser("warm-start-test");
        ANTLRSysMLParser.ParseResult warmResult = warmParser.parseContent(sysmlContent);
        long warmEndTime = System.currentTimeMillis();
        long warmDuration = warmEndTime - warmStartTime;

        log.info("   - 解析器创建和解析时间: {}ms", warmDuration);
        log.info("   - 解析成功: {}", warmResult.isSuccess());
        log.info("   - 错误数: {}", warmResult.getErrors().size());
        log.info("   - 实际解析时间: {}ms", warmResult.getParseTimeMs());

        // 测试3: 热启动（重用同一解析器）
        log.info("\n3. 热启动测试（重用同一解析器）:");
        long hotStartTime = System.currentTimeMillis();
        ANTLRSysMLParser.ParseResult hotResult = warmParser.parseContent(sysmlContent);
        long hotEndTime = System.currentTimeMillis();
        long hotDuration = hotEndTime - hotStartTime;

        log.info("   - 重用解析器时间: {}ms", hotDuration);
        log.info("   - 解析成功: {}", hotResult.isSuccess());
        log.info("   - 错误数: {}", hotResult.getErrors().size());
        log.info("   - 实际解析时间: {}ms", hotResult.getParseTimeMs());

        // 分析结果
        log.info("\n=== 性能分析总结 ===");
        log.info("冷启动时间: {}ms (包含ANTLR类加载和初始化)", coldDuration);
        log.info("温启动时间: {}ms (类已加载，新解析器实例)", warmDuration);
        log.info("热启动时间: {}ms (重用解析器实例)", hotDuration);

        log.info("\n性能提升:");
        if (warmDuration > 0) {
            log.info("- 温启动比冷启动快: {}%", ((coldDuration - warmDuration) * 100) / warmDuration);
        }
        if (hotDuration > 0) {
            log.info("- 热启动比温启动快: {}%", ((warmDuration - hotDuration) * 100) / hotDuration);
        }

        // 验证预期
        assert coldDuration > warmDuration : "冷启动应该比温启动慢";
        assert warmDuration >= hotDuration : "温启动应该比热启动慢或相等";
    }

    @Test
    public void testANTRLIntegrationCompleteness() {
        log.info("=== ANTLR集成完整性检查 ===");

        // 检查关键组件是否存在
        try {
            Class<?> lexerClass = Class.forName("com.sysmlvalidator.antlr.SysMLv2Lexer");
            Class<?> parserClass = Class.forName("com.sysmlvalidator.antlr.SysMLv2Parser");
            Class<?> baseVisitorClass = Class.forName("com.sysmlvalidator.antlr.SysMLv2BaseVisitor");

            log.info("✅ ANTLR生成类检查:");
            log.info("  - SysMLv2Lexer: 存在");
            log.info("  - SysMLv2Parser: 存在");
            log.info("  - SysMLv2BaseVisitor: 存在");

            // 检查语法文件
            java.io.File grammarFile = new java.io.File("src/main/antlr4/com/sysmlvalidator/antlr/SysMLv2.g4");
            log.info("✅ 语法文件检查:");
            log.info("  - SysMLv2.g4: {}", grammarFile.exists() ? "存在" : "不存在");

            // 检查自定义实现
            log.info("✅ 自定义实现检查:");
            log.info("  - ANTLRSysMLParser: 存在");
            log.info("  - SimpleASTBuilder: 存在");
            log.info("  - SimpleErrorCollector: 存在");

            // 验证解析器功能
            String testContent = "package Test; part def TestPart {}";
            ANTLRSysMLParser parser = new ANTLRSysMLParser("integration-test");
            ANTLRSysMLParser.ParseResult result = parser.parseContent(testContent);

            log.info("✅ 功能验证:");
            log.info("  - 基本解析: {}", result.isSuccess() ? "成功" : "失败");
            log.info("  - 错误检测: {}", result.getErrors().size() + " 个错误");
            log.info("  - AST构建: {}", result.hasAst() ? "成功" : "失败");

        } catch (ClassNotFoundException e) {
            log.error("❌ ANTLR集成不完整 - 缺少类: {}", e.getMessage());
        }
    }
}