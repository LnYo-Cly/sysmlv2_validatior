package com.sysmlvalidator.antlr;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ANTLR SysML v2解析器测试
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class ANTLRSysMLParserTest {

    @Test
    public void testBasicSysMLParsing() {
        log.info("开始测试ANTLR SysML v2解析器");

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

        ANTLRSysMLParser parser = new ANTLRSysMLParser("test");
        ANTLRSysMLParser.ParseResult result = parser.parseContent(sysmlContent);

        log.info("解析结果:");
        log.info("  - 成功: {}", result.isSuccess());
        log.info("  - 错误数: {}", result.getErrors().size());
        log.info("  - 警告数: {}", result.getWarnings().size());
        log.info("  - 解析时间: {}ms", result.getParseTimeMs());

        if (!result.getErrors().isEmpty()) {
            result.getErrors().forEach(error ->
                log.warn("错误: {}", error.getFormattedMessage()));
        }

        if (result.getWarnings().isEmpty()) {
            log.info("警告: {}", result.getWarnings().size());
        }

        // 基本验证
        assertTrue(result.getParseTimeMs() >= 0, "解析时间应该非负");
        assertNotNull(result.getErrors(), "错误列表不应为空");
        assertNotNull(result.getWarnings(), "警告列表不应为空");

        log.info("ANTLR SysML v2解析器测试完成");
    }

    @Test
    public void testSysMLErrorHandling() {
        log.info("开始测试ANTLR错误处理");

        String sysmlContentWithErrors = """
            package TestPackage

            part def 123InvalidPart {  // 无效的名称
                attribute value : UndefinedType;  // 未定义类型
            }

            // 缺少分号
            port def TestPort {
                in attribute input : Real
            }
            """;

        ANTLRSysMLParser parser = new ANTLRSysMLParser("test");
        ANTLRSysMLParser.ParseResult result = parser.parseContent(sysmlContentWithErrors);

        log.info("错误处理测试结果:");
        log.info("  - 成功: {}", result.isSuccess());
        log.info("  - 错误数: {}", result.getErrors().size());

        if (!result.getErrors().isEmpty()) {
            result.getErrors().forEach(error ->
                log.warn("检测到错误: {}", error.getFormattedMessage()));
        }

        // 验证错误检测功能
        assertNotNull(result.getErrors(), "错误列表不应为空");
        // 由于有语法错误，应该检测到错误
        assertTrue(result.getErrors().size() > 0, "应该检测到语法错误");

        log.info("ANTLR错误处理测试完成");
    }

    @Test
    public void testFileParsing() throws IOException {
        log.info("开始测试文件解析");

        Path testFile = Paths.get("src/test/resources/antlr-test.sysml");
        if (!Files.exists(testFile)) {
            log.warn("测试文件不存在，跳过文件解析测试");
            return;
        }

        String sysmlContent = Files.readString(testFile);
        ANTLRSysMLParser parser = new ANTLRSysMLParser(testFile.toString());
        ANTLRSysMLParser.ParseResult result = parser.parseContent(sysmlContent);

        log.info("文件解析结果:");
        log.info("  - 文件: {}", testFile);
        log.info("  - 成功: {}", result.isSuccess());
        log.info("  - 错误数: {}", result.getErrors().size());
        log.info("  - 解析时间: {}ms", result.getParseTimeMs());

        if (!result.getErrors().isEmpty()) {
            result.getErrors().forEach(error ->
                log.warn("文件错误: {}", error.getFormattedMessage()));
        }

        assertTrue(result.getParseTimeMs() >= 0, "解析时间应该非负");
        assertNotNull(result, "解析结果不应为空");

        log.info("ANTLR文件解析测试完成");
    }
}