package com.sysmlvalidator.test;

import com.sysmlvalidator.SysMLValidator;
import com.sysmlvalidator.ValidationResult;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 成功测试用例 - 验证正常使用标准类型的SysML v2代码
 */
public class SuccessTest {
    public static void main(String[] args) {
        System.out.println("=== SysML v2验证器成功测试 ===\n");

        SysMLValidator validator = new SysMLValidator();

        try {
            // 读取成功测试文件
            String content = Files.readString(Paths.get("src/test/resources/success-test.sysml"));

            System.out.println("测试内容:");
            System.out.println(content);
            System.out.println();

            ValidationResult result = validator.validateContent(content, "success-test");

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
                System.out.println("🎉 验证成功！SysML v2代码语法正确，所有类型都被正确识别。");
                System.out.println("系统库加载: " + validator.getParser().getSystemLibraryLoader().getTypeCount() + " 个类型");
            } else {
                System.out.println("❌ 验证失败，请检查错误信息。");
            }

        } catch (Exception e) {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n=== 测试完成 ===");
    }
}