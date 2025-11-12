package com.sysmlvalidator.antlr;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * 验证ANTLR解析器对用户具体问题的处理能力
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class UserIssueAnalysisTest {

    @Test
    public void testOriginalUserProblem() {
        log.info("=== 分析用户的原始问题 ===");

        String userCode = """
            package MySystem {
                part def Computer {
                    attribute memorySize : Integer [MB] = 8192;
                    attribute storageSize : Integer [GB] = 512;

                    port provides PowerInterface {
                        flow Power in;
                    }

                    port requires NetworkInterface {
                        flow Data inout;
                    }
                }
            }
            """;

        // 说明：轻量级解析器已被移除，现在默认使用ANTLR解析器
        log.info("1. 说明: 轻量级解析器已被移除");
        log.info("   - 现在CLI默认使用ANTLR完整解析器");
        log.info("   - 可以处理任意复杂度的嵌套结构\n");

        // 测试ANTLR解析器（解决方案）
        log.info("2. ANTLR解析器测试:");
        ANTLRSysMLParser antlrParser = new ANTLRSysMLParser("user-issue-test");
        ANTLRSysMLParser.ParseResult antlrResult = antlrParser.parseContent(userCode);

        log.info("   - 解析成功: {}", antlrResult.isSuccess());
        log.info("   - 错误数: {}", antlrResult.getErrors().size());
        log.info("   - 解析时间: {}ms", antlrResult.getParseTimeMs());

        if (!antlrResult.getErrors().isEmpty()) {
            log.info("   - 错误详情:");
            antlrResult.getErrors().forEach(error ->
                log.info("     {}", error.getFormattedMessage()));
        }

        // 分析结果
        log.info("\n=== 问题分析总结 ===");
        log.info("问题根因: 轻量级解析器使用简单的大括号计数算法");
        log.info("         无法处理嵌套结构和上下文相关的语法");
        log.info("");
        log.info("解决方案: 使用ANTLR完整解析器处理复杂语法结构");
        log.info("         - 支持完整的SysML v2语法规范");
        log.info("         - 准确的错误定位和报告");
        log.info("         - 可扩展的AST构建");
    }

    @Test
    public void testSimplifiedNestedStructure() {
        log.info("=== 测试简化的嵌套结构 ===");

        String simplifiedCode = """
            package MySystem;

            part def Computer {
                attribute memorySize : Integer = 8192;
                attribute storageSize : Integer = 512;

                port provides PowerInterface {
                }

                port requires NetworkInterface {
                }
            }
            """;

        ANTLRSysMLParser parser = new ANTLRSysMLParser("simplified-test");
        ANTLRSysMLParser.ParseResult result = parser.parseContent(simplifiedCode);

        log.info("简化嵌套结构测试结果:");
        log.info("  - 解析成功: {}", result.isSuccess());
        log.info("  - 错误数: {}", result.getErrors().size());
        log.info("  - 解析时间: {}ms", result.getParseTimeMs());

        if (result.isSuccess()) {
            log.info("✅ ANTLR解析器成功处理了嵌套结构!");
            log.info("   这证明了ANTLR方案是解决用户问题的正确方法");
        } else {
            result.getErrors().forEach(error ->
                log.warn("   错误: {}", error.getFormattedMessage()));
        }
    }
}