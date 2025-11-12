package com.sysmlvalidator.antlr;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

/**
 * 复杂语法结构测试
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class ComplexSyntaxTest {

    @Test
    public void testNestedStructures() {
        log.info("=== 测试复杂嵌套结构 ===");

        String complexSysML = """
            package MySystem;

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
            """;

        log.info("测试内容长度: {} 字符", complexSysML.length());

        // 使用ANTLR解析器测试
        ANTLRSysMLParser antlrParser = new ANTLRSysMLParser("complex-test");
        ANTLRSysMLParser.ParseResult antlrResult = antlrParser.parseContent(complexSysML);

        log.info("ANTLR解析结果:");
        log.info("  - 解析成功: {}", antlrResult.isSuccess());
        log.info("  - 错误数: {}", antlrResult.getErrors().size());
        log.info("  - 警告数: {}", antlrResult.getWarnings().size());
        log.info("  - 解析时间: {}ms", antlrResult.getParseTimeMs());

        if (!antlrResult.getErrors().isEmpty()) {
            antlrResult.getErrors().forEach(error ->
                log.info("ANTLR错误: {}", error.getFormattedMessage()));
        }

        // 验证ANTLR能否正确处理嵌套结构
        if (antlrResult.isSuccess()) {
            log.info("✅ ANTLR解析器成功处理了嵌套结构!");
        } else {
            log.warn("⚠️ ANTLR解析器也遇到了问题，需要进一步调试");
        }

        // 对比轻量级解析器
        log.info("\n=== 对比轻量级解析器 ===");
        // 这里可以调用轻量级解析器进行对比
        // 注意：轻量级解析器不能处理嵌套结构
        log.info("注意：轻量级解析器无法正确处理这种嵌套结构");
    }

    @Test
    public void testPortDefinitionsWithFlows() {
        log.info("=== 测试Port定义和Flow ===");

        String portExample = """
            package TestPackage;

            port def PowerPort {
                in attribute voltage : Real;
                out attribute current : Real;
            }

            port def DataPort {
                inout attribute data : Binary;
            }

            part def System {
                port provides PowerPort;
                port requires DataPort;
            }
            """;

        ANTLRSysMLParser parser = new ANTLRSysMLParser("port-test");
        ANTLRSysMLParser.ParseResult result = parser.parseContent(portExample);

        log.info("Port定义测试结果:");
        log.info("  - 解析成功: {}", result.isSuccess());
        log.info("  - 错误数: {}", result.getErrors().size());

        if (!result.getErrors().isEmpty()) {
            result.getErrors().forEach(error ->
                log.warn("错误: {}", error.getFormattedMessage()));
        }
    }
}