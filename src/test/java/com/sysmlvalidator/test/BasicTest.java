package com.sysmlvalidator.test;

import com.sysmlvalidator.SysMLValidator;
import com.sysmlvalidator.ValidationResult;

/**
 * 基本功能测试
 */
public class BasicTest {
    public static void main(String[] args) {
        System.out.println("开始测试简化版SysML v2解析器...");

        SysMLValidator validator = new SysMLValidator();

        // 测试1: 简单的SysML v2定义
        String testContent1 = "package test;\n\npart def Device {\n    attribute power : Power;\n}\n\npart def Computer {\n    parts\n        cpu : Device[1];\n    attributes\n        status : String;\n}";

        System.out.println("\n=== 测试1: 正常SysML v2内容 ===");
        System.out.println("输入内容:");
        System.out.println(testContent1);

        try {
            ValidationResult result1 = validator.validateContent(testContent1, "test1");
            System.out.println("\n验证结果:");
            System.out.println("成功: " + result1.isSuccess());
            System.out.println("处理时间: " + result1.getProcessingTimeMs() + "ms");
            if (!result1.getErrorReporter().getErrors().isEmpty()) {
                System.out.println("错误:");
                result1.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }
            if (!result1.getErrorReporter().getWarnings().isEmpty()) {
                System.out.println("警告:");
                result1.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }
        } catch (Exception e) {
            System.out.println("测试1异常: " + e.getMessage());
            e.printStackTrace();
        }

        // 测试2: 包含拼写错误的内容
        String testContent2 = "package test;\n\npart def Devcie {\n    attribute powerr : Power;\n}\n\npart def Computer {\n    parts\n        cpu : Devcie[1];\n}";

        System.out.println("\n=== 测试2: 包含拼写错误的内容 ===");
        System.out.println("输入内容:");
        System.out.println(testContent2);

        try {
            ValidationResult result2 = validator.validateContent(testContent2, "test2");
            System.out.println("\n验证结果:");
            System.out.println("成功: " + result2.isSuccess());
            System.out.println("处理时间: " + result2.getProcessingTimeMs() + "ms");
            if (!result2.getErrorReporter().getErrors().isEmpty()) {
                System.out.println("错误:");
                result2.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }
            if (!result2.getErrorReporter().getWarnings().isEmpty()) {
                System.out.println("警告:");
                result2.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }
        } catch (Exception e) {
            System.out.println("测试2异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n测试完成!");
    }
}