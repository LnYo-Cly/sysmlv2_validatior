# SysML v2 Validator 增强错误报告系统

## 概述

本文档描述了SysML v2验证器的增强错误报告系统，专注于为语法分析工具提供更精确、有用的错误信息。

## 核心功能

### 1. 丰富的上下文信息

#### 错误上下文显示
- **错误行高亮**: 清晰标识错误发生的确切位置
- **前后代码**: 显示错误行前后2-3行代码上下文
- **位置指示**: 精确的行号和列号定位
- **字符指示**: 使用箭头或下划线指示具体错误字符

#### 上下文信息结构
```
错误在第3行第17列:
  1 | package TestPackage;
  2 |
  3 | part def TestPart {
    |                 ^^^^^^^^
  4 |     attribute value : UndefinedType;
  5 | }
```

### 2. 可配置的详细程度

#### 简洁模式 (Concise)
```
❌ 第3行: 未定义的类型 'UndefinedType'
```

#### 标准模式 (Standard) - 默认
```
❌ 语法错误: 未定义的类型 'UndefinedType'
   位置: 第3行第17列
   建议: 使用已定义的类型如 'Real', 'String', 'Integer'
```

#### 详细模式 (Verbose)
```
❌ 类型错误: 未定义的类型 'UndefinedType'
   文件: model.sysml
   位置: 第3行第17列
   上下文:
     1 | package TestPackage;
     2 |
     3 | part def TestPart {
     4 |     attribute value : UndefinedType;
     5 | }

   分析: 在Part定义中引用了未知的类型 'UndefinedType'
   建议: 检查类型拼写或使用标准类型 (Real, String, Integer, Boolean)
   相关: SysML v2标准类型参考: https://github.com/Systems-Modeling/SysML-v2-Release
```

### 3. 错误类别分类

#### 语法错误 (SYNTAX_ERROR)
- **大括号不平衡**: 缺少或多出大括号
- **关键字错误**: 错误的关键字使用
- **标点符号错误**: 缺少分号、冒号等
- **结构不完整**: 不完整的语法结构

#### 语义错误 (SEMANTIC_ERROR)
- **未定义类型**: 引用了未定义的类型
- **重复定义**: 同一标识符被多次定义
- **作用域错误**: 标识符超出作用域

#### 类型错误 (TYPE_ERROR)
- **类型不匹配**: 赋值或使用的类型不正确
- **类型引用错误**: 引用了不存在的类型
- **泛型错误**: 泛型类型使用错误

#### 结构错误 (STRUCTURE_ERROR)
- **嵌套错误**: 不合理的嵌套结构
- **继承错误**: 继承关系错误
- **连接错误**: 部件连接定义错误

## 实现方案

### 增强的ValidationException类

```java
public class EnhancedValidationException {
    private final String message;
    private final int lineNumber;
    private final int columnNumber;
    private final ErrorCategory category;
    private final String contextBefore;
    private final String errorLine;
    private final String contextAfter;
    private final List<String> suggestions;
    private final String errorCode;
}
```

### 错误上下文收集器

```java
public class ErrorContextCollector {
    public static ErrorContext collectContext(String[] lines, int lineNum, int columnNum, int contextLines) {
        int startLine = Math.max(0, lineNum - contextLines - 1);
        int endLine = Math.min(lines.length - 1, lineNum + contextLines - 1);

        StringBuilder before = new StringBuilder();
        StringBuilder after = new StringBuilder();

        for (int i = startLine; i < lineNum - 1; i++) {
            before.append(String.format("%4d | %s%n", i + 1, lines[i]));
        }

        for (int i = lineNum; i <= endLine; i++) {
            after.append(String.format("%4d | %s%n", i + 1, lines[i]));
        }

        return new ErrorContext(before.toString(), lines[lineNum - 1], after.toString());
    }
}
```

### 报告格式化器

```java
public class ErrorReportFormatter {
    public enum VerbosityLevel {
        CONCISE,    // 简洁模式
        STANDARD,   // 标准模式
        VERBOSE     // 详细模式
    }

    public String formatError(EnhancedValidationException error, VerbosityLevel level) {
        switch (level) {
            case CONCISE:
                return formatConcise(error);
            case STANDARD:
                return formatStandard(error);
            case VERBOSE:
                return formatVerbose(error);
            default:
                return formatStandard(error);
        }
    }
}
```

## 使用示例

### 基础用法

```java
// 创建增强的错误报告器
EnhancedErrorReporter reporter = new EnhancedErrorReporter();

// 设置详细程度
reporter.setVerbosityLevel(VerbosityLevel.STANDARD);

// 添加带上下文的错误
String[] lines = content.split("\n");
ErrorContext context = ErrorContextCollector.collectContext(lines, 3, 17, 2);
reporter.addError("未定义的类型 'UndefinedType'", 3, 17,
                  ErrorCategory.TYPE_ERROR, context,
                  Arrays.asList("使用 Real, String 或 Integer"));

// 生成报告
String report = reporter.generateReport();
System.out.println(report);
```

### 输出示例

#### 简洁模式输出
```
❌ 第3行: 未定义的类型 'UndefinedType'
❌ 第4行: 未定义的类型 'Strng'
✅ 2个错误发现
```

#### 标准模式输出
```
❌ 类型错误: 未定义的类型 'UndefinedType'
   位置: 第3行第17列
   建议: 使用标准类型如 'Real', 'String', 'Integer'

❌ 类型错误: 未定义的类型 'Strng'
   位置: 第4行第17列
   建议: 可能意指 'String'

📊 总结: 2个错误, 0个警告
```

#### 详细模式输出
```
❌ 类型错误: 未定义的类型 'UndefinedType'
   文件: model.sysml
   位置: 第3行第17列
   错误代码: TYPE_UNDEFINED

   代码上下文:
     1 | package TestPackage;
     2 |
     3 | part def TestPart {
     4 |     attribute value : UndefinedType;
     5 |     attribute name : String;
     6 | }

   分析: 在Part定义 'TestPart' 中引用了未知的类型 'UndefinedType'
   建议:
     • 检查类型拼写是否正确
     • 使用SysML v2标准类型: Real, String, Integer, Boolean
     • 确保类型已在此文件之前定义

   相关信息:
     • SysML v2标准类型参考: https://github.com/Systems-Modeling/SysML-v2-Release
     • 类型定义应该在Part定义之前

❌ 类型错误: 未定义的类型 'Strng'
   文件: model.sysml
   位置: 第4行第17列
   错误代码: TYPE_UNDEFINED

   代码上下文:
     2 |
     3 | part def TestPart {
     4 |     attribute name : Strng;
     5 |     attribute count : Integer;
     6 | }

   分析: 可能是拼写错误，'Strng' 与标准类型 'String' 相似
   相似度: 83.3%

   建议:
     • 最可能的修正: 使用 'String'
     • 其他可能: 'Strong' (如果需要自定义类型)

   快速修复: 将 'Strng' 改为 'String'

📊 验证统计:
   • 总行数: 6行
   • 错误数: 2个
   • 警告数: 0个
   • 处理时间: 3ms
```

## 配置选项

### 错误报告配置

```java
// 配置详细程度
ErrorReporterConfig config = new ErrorReporterConfig()
    .setVerbosityLevel(VerbosityLevel.STANDARD)
    .setContextLines(3)                    // 上下文行数
    .setMaxSuggestions(3)                   // 最大建议数量
    .showErrorCode(true)                   // 显示错误代码
    .showLineNumbers(true)                 // 显示行号
    .enableColorOutput(true)               // 彩色输出
    .enableEmojis(true);                   // 启用表情符号
```

### 环境变量配置

```bash
# 设置详细程度
export SYSML_VALIDATOR_VERBOSITY=STANDARD

# 设置上下文行数
export SYSML_VALIDATOR_CONTEXT_LINES=3

# 启用彩色输出
export SYSML_VALIDATOR_COLOR_OUTPUT=true
```

## 性能考虑

### 上下文收集优化
- **延迟加载**: 只在需要时收集上下文信息
- **行缓存**: 缓存已分割的行数组
- **上下文限制**: 限制上下文行数避免内存过度使用

### 建议生成优化
- **缓存相似性计算**: 缓存字符串相似度计算结果
- **限制建议数量**: 限制返回的建议数量
- **快速匹配**: 优先显示最可能的修正建议

## 集成到现有系统

### 向后兼容
- 保持现有API不变
- 新功能通过配置选项启用
- 默认使用标准模式

### 渐进式升级
```java
// 现有代码继续工作
ErrorReporter oldReporter = new ErrorReporter();

// 新功能需要显式启用
EnhancedErrorReporter enhancedReporter = new EnhancedErrorReporter();
enhancedReporter.setVerbosityLevel(VerbosityLevel.VERBOSE);
```

## 测试验证

### 错误报告测试用例
1. **上下文准确性测试**: 验证上下文行数和内容正确
2. **详细程度测试**: 验证三种模式的输出格式
3. **错误分类测试**: 验证错误类别分配正确
4. **建议质量测试**: 验证建议的相关性和准确性
5. **性能测试**: 验证增强功能不影响解析性能

### 用户体验测试
1. **可读性测试**: 验证错误报告易于理解
2. **实用性测试**: 验证建议能帮助用户快速修复问题
3. **一致性测试**: 验证同类错误的报告格式一致

---

这个增强的错误报告系统将为SysML v2验证器用户提供更精确、更有用的错误信息，显著提升调试效率和用户体验。