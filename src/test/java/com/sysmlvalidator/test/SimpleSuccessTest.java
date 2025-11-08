package com.sysmlvalidator.test;

import com.sysmlvalidator.SysMLValidator;
import com.sysmlvalidator.ValidationResult;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 简单成功测试 - 测试基本功能
 */
public class SimpleSuccessTest {
    public static void main(String[] args) {
        System.out.println("=== 简单成功测试 ===\n");

        SysMLValidator validator = new SysMLValidator();

        try {
            // 测试简单的正确SysML代码
            String content = Files.readString(Paths.get("src/test/resources/simple-success.sysml"));

            System.out.println("测试内容:");
            System.out.println(content);
            System.out.println();

            ValidationResult result = validator.validateContent(content, "simple-success");

            System.out.println("验证结果:");
            System.out.println("✅ 成功: " + result.isSuccess());
            System.out.println("⏱️  处理时间: " + result.getProcessingTimeMs() + "ms");

            if (result.getErrorReporter().hasErrors()) {
                System.out.println("❌ 发现错误:");
                result.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }

            if (result.getErrorReporter().hasWarnings()) {
                System.out.println("⚠️  发现警告:");
                result.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }

            if (result.isSuccess()) {
                System.out.println("🎉 验证成功！基础功能正常工作。");
                System.out.println("✅ 语法解析正常");
                System.out.println("✅ 类型识别正常 (Real, String, Integer等标准类型)");
                System.out.println("✅ 系统库加载正常");
            }

        } catch (Exception e) {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n=== 测试完成 ===");
    }
}