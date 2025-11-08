package com.sysmlvalidator.test;

import com.sysmlvalidator.SysMLValidator;
import com.sysmlvalidator.ValidationResult;

/**
 * 轻量级SysML解析器测试
 */
public class LightweightParserTest {
    public static void main(String[] args) {
        System.out.println("=== 轻量级SysML v2解析器功能测试 ===\n");

        SysMLValidator validator = new SysMLValidator();

        // 测试1: 正常的SysML v2语法
        testValidSyntax(validator);

        // 测试2: 包含拼写错误的类型引用
        testTypeSpellingErrors(validator);

        // 测试3: 包含语法错误的内容
        testSyntaxErrors(validator);

        // 测试4: 复杂的嵌套结构
        testComplexStructure(validator);

        System.out.println("\n=== 测试完成 ===");
    }

    private static void testValidSyntax(SysMLValidator validator) {
        System.out.println("【测试1】正常SysML v2语法验证");
        System.out.println("----------------------------------------");

        String testContent = """
            package VehicleModel {

                part def Vehicle {
                    attribute mass : Real;
                    attribute name : String;
                    parts
                        engine : Engine[1];
                        wheels : Wheel[4];
                }

                part def Engine {
                    attribute power : Real;
                    attribute displacement : Real;
                }

                part def Wheel {
                    attribute radius : Real;
                    attribute rotation : Integer;
                }
            }
            """;

        System.out.println("输入内容:");
        System.out.println(testContent);

        try {
            ValidationResult result = validator.validateContent(testContent, "test1");
            System.out.println("\n验证结果:");
            System.out.println("✅ 成功: " + result.isSuccess());
            System.out.println("⏱️  处理时间: " + result.getProcessingTimeMs() + "ms");

            if (!result.getErrorReporter().getErrors().isEmpty()) {
                System.out.println("❌ 发现错误:");
                result.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }

            if (!result.getErrorReporter().getWarnings().isEmpty()) {
                System.out.println("⚠️  发现警告:");
                result.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }

            if (result.isSuccess()) {
                System.out.println("✅ 语法验证通过！");
            }

        } catch (Exception e) {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n" + "=".repeat(50) + "\n");
    }

    private static void testTypeSpellingErrors(SysMLValidator validator) {
        System.out.println("【测试2】拼写错误检测");
        System.out.println("----------------------------------------");

        String testContent = """
            package SpellingTest {

                part def Devcie {  // 拼写错误: Device
                    attribute powerr : Real;  // 拼写错误: power
                    attribute weigh : Real;    // 拼写错误: weight
                }

                part def Computer {
                    parts
                        cpu : Devcie[1];  // 引用错误的类型名
                        memory : Memmory[1];  // 拼写错误: Memory
                }
            }
            """;

        System.out.println("输入内容:");
        System.out.println(testContent);

        try {
            ValidationResult result = validator.validateContent(testContent, "test2");
            System.out.println("\n验证结果:");
            System.out.println("✅ 成功: " + result.isSuccess());
            System.out.println("⏱️  处理时间: " + result.getProcessingTimeMs() + "ms");

            if (!result.getErrorReporter().getErrors().isEmpty()) {
                System.out.println("❌ 发现错误 (应该检测到未定义类型):");
                result.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }

            if (!result.getErrorReporter().getWarnings().isEmpty()) {
                System.out.println("⚠️  发现警告:");
                result.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }

            if (!result.isSuccess()) {
                System.out.println("✅ 成功检测到语法/语义错误！");
            }

        } catch (Exception e) {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n" + "=".repeat(50) + "\n");
    }

    private static void testSyntaxErrors(SysMLValidator validator) {
        System.out.println("【测试3】语法错误检测");
        System.out.println("----------------------------------------");

        String testContent = """
            package SyntaxTest {

                part def BadExample
                    // 缺少开大括号

                attribute badAttribute : String  // 缺少分号

                part def AnotherBad {
                    attribute good : Real;
                }
                // 缺少包结束大括号
            """;

        System.out.println("输入内容:");
        System.out.println(testContent);

        try {
            ValidationResult result = validator.validateContent(testContent, "test3");
            System.out.println("\n验证结果:");
            System.out.println("✅ 成功: " + result.isSuccess());
            System.out.println("⏱️  处理时间: " + result.getProcessingTimeMs() + "ms");

            if (!result.getErrorReporter().getErrors().isEmpty()) {
                System.out.println("❌ 发现错误 (应该检测到语法错误):");
                result.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }

            if (!result.getErrorReporter().getWarnings().isEmpty()) {
                System.out.println("⚠️  发现警告:");
                result.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }

            if (!result.isSuccess()) {
                System.out.println("✅ 成功检测到语法错误！");
            }

        } catch (Exception e) {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n" + "=".repeat(50) + "\n");
    }

    private static void testComplexStructure(SysMLValidator validator) {
        System.out.println("【测试4】复杂嵌套结构");
        System.out.println("----------------------------------------");

        String testContent = """
            package ComplexTest {

                part def System {
                    parts
                        controller : Controller[1];
                        sensors : Sensor[1..*];
                        actuators : Actuator[1..*];

                    connections
                        sensorToController : Sensor connections to controller;
                        controllerToActuator : Controller connections to actuators;
                }

                abstract part def Component {
                    attribute status : String;
                    attribute enabled : Boolean;
                }

                part def Controller specializes Component {
                    attributes
                        processingSpeed : Real;
                        memorySize : Integer;
                }

                part def Sensor specializes Component {
                    attributes
                        sensitivity : Real;
                        accuracy : Real;
                }

                part def Actuator specializes Component {
                    attributes
                        maxForce : Real;
                        responseTime : Real;
                }
            }
            """;

        System.out.println("输入内容:");
        System.out.println(testContent);

        try {
            ValidationResult result = validator.validateContent(testContent, "test4");
            System.out.println("\n验证结果:");
            System.out.println("✅ 成功: " + result.isSuccess());
            System.out.println("⏱️  处理时间: " + result.getProcessingTimeMs() + "ms");

            if (!result.getErrorReporter().getErrors().isEmpty()) {
                System.out.println("❌ 发现错误:");
                result.getErrorReporter().getErrors().forEach(error ->
                    System.out.println("  - " + error.getFormattedMessage()));
            }

            if (!result.getErrorReporter().getWarnings().isEmpty()) {
                System.out.println("⚠️  发现警告:");
                result.getErrorReporter().getWarnings().forEach(warning ->
                    System.out.println("  - " + warning.getFormattedMessage()));
            }

            if (result.isSuccess()) {
                System.out.println("✅ 复杂结构验证通过！");
            }

        } catch (Exception e) {
            System.out.println("❌ 测试异常: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n" + "=".repeat(50) + "\n");
    }
}