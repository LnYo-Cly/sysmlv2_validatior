# SysML v2 Validator 测试用例和边界条件覆盖

## 目录

1. [测试架构概述](#测试架构概述)
2. [现有测试用例分析](#现有测试用例分析)
3. [边界条件测试](#边界条件测试)
4. [错误场景测试](#错误场景测试)
5. [性能测试](#性能测试)
6. [集成测试](#集成测试)
7. [测试覆盖率分析](#测试覆盖率分析)
8. [测试最佳实践](#测试最佳实践)

## 测试架构概述

### 测试层次结构

```
测试金字塔
┌─────────────────────────────────────┐
│           E2E测试 (5%)               │  ← 端到端集成测试
├─────────────────────────────────────┤
│         集成测试 (15%)               │  ← 组件间集成
├─────────────────────────────────────┤
│         单元测试 (80%)               │  ← 核心功能测试
└─────────────────────────────────────┘
```

### 测试分类

| 测试类型 | 目标 | 覆盖范围 | 执行频率 |
|----------|------|----------|----------|
| **单元测试** | 验证核心功能 | 类和方法级别 | 每次构建 |
| **集成测试** | 验证组件协作 | 模块间交互 | 每日构建 |
| **性能测试** | 验证性能指标 | 响应时间和吞吐量 | 每周 |
| **边界测试** | 验证极限条件 | 边界值和异常情况 | 每次发布 |
| **回归测试** | 验证功能完整性 | 全部功能点 | 每次发布 |

## 现有测试用例分析

### 当前测试文件结构

```
src/test/
├── java/com/sysmlvalidator/test/
│   ├── BasicTest.java           # 基础功能测试
│   ├── LightweightParserTest.java # 轻量级解析器测试
│   ├── SimpleSuccessTest.java   # 简单成功案例测试
│   └── SuccessTest.java         # 成功案例测试
└── resources/
    ├── simple-success.sysml     # 简单成功模型
    ├── simple-test.sysml        # 基础测试模型
    └── success-test.sysml       # 成功测试模型
```

### 现有测试用例评估

#### ✅ 已覆盖的测试场景

1. **基础语法验证**
   - 包声明解析
   - Part定义验证
   - 属性定义检查
   - 类型引用验证

2. **成功场景测试**
   - 标准模型验证
   - 系统库类型使用
   - 基本结构完整性

3. **解析器核心功能**
   - 正则表达式匹配
   - 错误位置定位
   - 类型系统验证

#### ❌ 缺失的测试场景

1. **边界条件测试**
   - 空文件处理
   - 超大文件处理
   - 特殊字符处理
   - 嵌套层级限制

2. **错误场景覆盖**
   - 各种语法错误
   - 类型错误组合
   - 系统库错误
   - 内存限制场景

3. **性能测试**
   - 大文件处理性能
   - 内存使用监控
   - 并发处理测试

4. **集成测试**
   - CLI接口测试
   - 文件I/O测试
   - 系统集成测试

## 边界条件测试

### 测试用例1: 空文件处理

#### 测试文件: `test_boundary_empty_file.sysml`

```sysml
# 完全空文件
```

#### 测试代码

```java
@Test
public void testEmptyFile() {
    String content = "";
    ValidationResult result = validator.validateContent(content, "empty");

    // 空文件应该成功，因为没有错误
    assertTrue(result.isSuccess());
    assertEquals(0, result.getErrorReporter().getErrors().size());
}
```

#### 预期结果

```
✅ 验证通过
   - 空文件处理正常
   - 无错误或警告
```

### 测试用例2: 仅包含注释的文件

#### 测试文件: `test_boundary_comments_only.sysml`

```sysml
// 这是一个仅包含注释的文件
/*
 * 多行注释
 * 用于测试注释处理
 */
package CommentTest; // 这行实际上应该被识别

// 结尾注释
```

#### 测试代码

```java
@Test
public void testCommentsOnlyFile() {
    String content = """
        // 仅包含注释的文件
        package CommentTest;

        // 更多注释
        """;

    ValidationResult result = validator.validateContent(content, "comments");

    // 应该能识别包声明，忽略注释
    assertTrue(result.isSuccess());
}
```

### 测试用例3: 极大嵌套层级

#### 测试文件: `test_boundary_deep_nesting.sysml`

```sysml
package DeepNestingTest;

part def Level1 {
    part level2 : Level2 {
        part level3 : Level3 {
            part level4 : Level4 {
                part level5 : Level5 {
                    part level6 : Level6 {
                        part level7 : Level7 {
                            part level8 : Level8 {
                                part level9 : Level9 {
                                    part level10 : Level10 {
                                        attribute deepValue : Real;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 定义各级Part
part def Level2 {}
part def Level3 {}
part def Level4 {}
part def Level5 {}
part def Level6 {}
part def Level7 {}
part def Level8 {}
part def Level9 {}
part def Level10 {}
```

#### 测试代码

```java
@Test
public void testDeepNesting() {
    String content = Files.readString(Paths.get("test_boundary_deep_nesting.sysml"));
    ValidationResult result = validator.validateContent(content, "deep_nesting");

    // 深度嵌套应该被正确处理
    assertTrue(result.isSuccess());

    // 验证所有层级都被识别
    assertTrue(result.toString().contains("Level1"));
    assertTrue(result.toString().contains("Level10"));
}
```

### 测试用例4: 超长标识符

#### 测试文件: `test_boundary_long_identifiers.sysml`

```sysml
package LongIdentifierTest;

part def ThisIsAVeryLongPartDefinitionNameThatExceedsNormalLimitsAndShouldStillBeHandledCorrectlyByTheParser {
    attribute thisIsAVeryLongAttributeNameThatShouldAlsoBeHandledCorrectly : Real;
    attribute anotherLongAttributeNameToTestTheParserCapabilities : String;
}

port def ThisIsAVeryLongPortDefinitionNameThatTestsTheParserAbilityToHandleLongIdentifiers {
    in attribute longInputAttributeName : Real;
    out attribute longOutputAttributeName : Boolean;
}
```

#### 测试代码

```java
@Test
public void testLongIdentifiers() {
    String content = Files.readString(Paths.get("test_boundary_long_identifiers.sysml"));
    ValidationResult result = validator.validateContent(content, "long_identifiers");

    // 长标识符应该被正确处理
    assertTrue(result.isSuccess());

    // 验证长标识符被识别
    assertFalse(result.toString().contains("未定义的类型"));
}
```

### 测试用例5: 特殊字符处理

#### 测试文件: `test_boundary_special_characters.sysml`

```sysml
package SpecialCharactersTest;

part def TestSpecialChars {
    // 测试各种特殊字符在属性值中
    attribute valueWithQuotes : String;
    attribute valueWithUnicode : String;
    attribute valueWithSymbols : String;
}

part def 测试中文Part {  // 中文标识符
    attribute 值 : Real;
    attribute 名称 : String;
}
```

#### 测试代码

```java
@Test
public void testSpecialCharacters() {
    String content = Files.readString(Paths.get("test_boundary_special_characters.sysml"));
    ValidationResult result = validator.validateContent(content, "special_chars");

    // 特殊字符处理结果取决于解析器设计
    // 这里测试解析器不会崩溃
    assertNotNull(result);
}
```

### 测试用例6: 极大文件处理

#### 生成超大测试文件

```java
@Test
public void testLargeFile() throws IOException {
    // 生成一个大型SysML文件（10000行）
    StringBuilder content = new StringBuilder();
    content.append("package LargeFileTest;\n\n");

    // 生成大量Part定义
    for (int i = 1; i <= 1000; i++) {
        content.append(String.format("part def Part%d {\n", i));
        content.append("    attribute id : Integer;\n");
        content.append("    attribute name : String;\n");
        content.append("    attribute value : Real;\n");
        content.append("}\n\n");
    }

    // 生成大量连接
    content.append("part def LargeSystem {\n");
    for (int i = 1; i < 1000; i++) {
        content.append(String.format("    part component%d : Part%d;\n", i, i));
    }

    for (int i = 1; i < 999; i++) {
        content.append(String.format("    connection conn%d\n", i));
        content.append(String.format("        connect component%d.somePort to component%d.somePort;\n", i, i + 1));
    }
    content.append("}\n");

    // 测试解析性能
    long startTime = System.currentTimeMillis();
    ValidationResult result = validator.validateContent(content.toString(), "large_file");
    long endTime = System.currentTimeMillis();

    // 验证性能指标
    assertTrue("大文件解析时间应该在合理范围内", (endTime - startTime) < 10000); // 10秒内

    // 验证结果正确性
    assertTrue(result.isSuccess());
}
```

## 错误场景测试

### 测试用例7: 语法错误组合

#### 测试文件: `test_error_syntax_combinations.sysml`

```sysml
package SyntaxErrorTest;

// 错误1: 缺少part关键字
def MissingPartKeyword {
    attribute value : Real;
}

// 错误2: 缺少冒号
part def TypeSyntaxError {
    attribute value Real;  // 缺少冒号
}

// 错误3: 多余的分号
part def ExtraSemicolonTest {
    attribute value : Real;;
    attribute name : String;
}

// 错误4: 不匹配的大括号
part def BraceMismatchTest {
    attribute value : Real;
    // 缺少闭合大括号

part def AnotherTest {  // 多余的闭合大括号
}
}
```

#### 测试代码

```java
@Test
public void testSyntaxErrorCombinations() {
    String content = Files.readString(Paths.get("test_error_syntax_combinations.sysml"));
    ValidationResult result = validator.validateContent(content, "syntax_errors");

    // 应该检测到多个语法错误
    assertFalse(result.isSuccess());
    assertTrue("应该检测到语法错误", result.getErrorReporter().hasErrors());

    // 验证错误位置准确性
    List<ValidationError> errors = result.getErrorReporter().getErrors();
    assertTrue("应该有多个错误", errors.size() >= 3);
}
```

### 测试用例8: 类型错误组合

#### 测试文件: `test_error_type_combinations.sysml`

```sysml
package TypeErrorTest;

// 错误1: 未定义的基本类型
part def UndefinedBasicType {
    attribute value : UndefinedType;  // 完全未定义
}

// 错误2: 拼写错误的标准类型
part def MisspelledStandardType {
    attribute value : Strng;          // 应该是String
    attribute count : Intger;         // 应该是Integer
    attribute flag : Boolen;          // 应该是Boolean
}

// 错误3: 复杂类型错误
part def ComplexTypeError {
    attribute value : VeryComplexUndefinedType<AnotherUndefinedType>;
}

// 错误4: 混合错误
part def MixedErrors {
    attribute value1 : UndefinedType1;
    attribute value2 : Strng;
    attribute value3 : UndefinedType2<Real>;
}
```

#### 测试代码

```java
@Test
public void testTypeErrorCombinations() {
    String content = Files.readString(Paths.get("test_error_type_combinations.sysml"));
    ValidationResult result = validator.validateContent(content, "type_errors");

    // 应该检测到类型错误
    assertFalse(result.isSuccess());
    assertTrue("应该检测到类型错误", result.getErrorReporter().hasErrors());

    // 验证建议功能
    List<ValidationError> errors = result.getErrorReporter().getErrors();
    boolean hasSuggestions = errors.stream()
        .anyMatch(error -> error.getMessage().contains("建议使用"));
    assertTrue("应该提供类型建议", hasSuggestions);
}
```

### 测试用例9: 系统库错误

#### 测试文件: `test_error_system_library.sysml`

```sysml
package SystemLibraryErrorTest;

// 错误1: 使用不存在的系统库类型
part def SystemLibraryError1 {
    attribute value : NonExistentSystemType;
}

// 错误2: 错误的系统库引用
part def SystemLibraryError2 {
    attribute value : SysML::Collections::NonExistentCollection;
}

// 错误3: 内核库错误
part def SystemLibraryError3 {
    attribute value : Kernel::NonExistentKernelType;
}
```

#### 测试代码

```java
@Test
public void testSystemLibraryErrors() {
    String content = Files.readString(Paths.get("test_error_system_library.sysml"));
    ValidationResult result = validator.validateContent(content, "system_lib_errors");

    // 应该检测到系统库类型错误
    assertFalse(result.isSuccess());

    // 验证系统库加载状态
    SystemLibraryLoader loader = validator.getParser().getSystemLibraryLoader();
    assertTrue("系统库应该已加载", loader.isInitialized());
    assertTrue("应该包含标准类型", loader.hasType("String"));
    assertTrue("应该包含标准类型", loader.hasType("Real"));
}
```

### 测试用例10: 内存限制测试

#### 测试代码

```java
@Test
public void testMemoryLimit() {
    // 创建会导致内存压力的模型
    StringBuilder content = new StringBuilder();
    content.append("package MemoryTest;\n\n");

    // 创建大量重复内容
    for (int i = 0; i < 100000; i++) {
        content.append(String.format(
            "part def Part%d {\n" +
            "    attribute attr1 : Real;\n" +
            "    attribute attr2 : String;\n" +
            "    attribute attr3 : Integer;\n" +
            "    attribute attr4 : Boolean;\n" +
            "    attribute attr5 : Real;\n" +
            "}\n\n", i));
    }

    // 监控内存使用
    Runtime runtime = Runtime.getRuntime();
    long beforeMemory = runtime.totalMemory() - runtime.freeMemory();

    try {
        ValidationResult result = validator.validateContent(content.toString(), "memory_test");

        long afterMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = afterMemory - beforeMemory;

        // 验证内存使用在合理范围内
        assertTrue("内存使用应该在合理范围内", memoryUsed < 100 * 1024 * 1024); // 100MB

        // 即使在内存压力下，也应该能返回结果
        assertNotNull(result);

    } catch (OutOfMemoryError e) {
        fail("验证器应该能处理大文件而不出现内存溢出");
    }
}
```

## 性能测试

### 测试用例11: 启动性能测试

#### 测试代码

```java
@Test
public void testStartupPerformance() {
    int iterations = 10;
    List<Long> startupTimes = new ArrayList<>();

    for (int i = 0; i < iterations; i++) {
        // 创建新的验证器实例测试启动时间
        long startTime = System.nanoTime();
        SysMLValidator freshValidator = new SysMLValidator();
        long endTime = System.nanoTime();

        long startupTime = (endTime - startTime) / 1_000_000; // 转换为毫秒
        startupTimes.add(startupTime);
    }

    // 计算平均启动时间
    double averageStartup = startupTimes.stream()
        .mapToLong(Long::longValue)
        .average()
        .orElse(0.0);

    // 验证启动性能要求
    assertTrue("平均启动时间应该小于2秒", averageStartup < 2000);

    // 验证启动时间稳定性
    double variance = startupTimes.stream()
        .mapToDouble(time -> Math.pow(time - averageStartup, 2))
        .average()
        .orElse(0.0);

    assertTrue("启动时间应该稳定", variance < 100000); // 方差应该较小
}
```

### 测试用例12: 解析性能基准测试

#### 测试代码

```java
@Test
public void testParsingPerformanceBenchmark() {
    // 定义不同大小的测试文件
    int[] fileSizes = {100, 500, 1000, 5000, 10000}; // 行数

    for (int size : fileSizes) {
        String content = generateTestFile(size);

        // 预热JVM
        for (int i = 0; i < 5; i++) {
            validator.validateContent(content, "warmup_" + size);
        }

        // 性能测试
        List<Long> parseTimes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            long startTime = System.nanoTime();
            ValidationResult result = validator.validateContent(content, "perf_test_" + size);
            long endTime = System.nanoTime();

            parseTimes.add((endTime - startTime) / 1_000_000); // 毫秒

            assertTrue("解析应该成功", result.isSuccess());
        }

        // 计算统计数据
        double avgTime = parseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maxTime = parseTimes.stream().mapToLong(Long::longValue).max().orElse(0L);
        long minTime = parseTimes.stream().mapToLong(Long::longValue).min().orElse(0L);

        System.out.printf("文件大小: %d行, 平均时间: %.2fms, 最大: %dms, 最小: %dms%n",
                         size, avgTime, maxTime, minTime);

        // 性能要求验证
        if (size <= 1000) {
            assertTrue("小文件应该在100ms内解析完成", avgTime < 100);
        } else if (size <= 5000) {
            assertTrue("中等文件应该在500ms内解析完成", avgTime < 500);
        } else {
            assertTrue("大文件应该在2000ms内解析完成", avgTime < 2000);
        }
    }
}

private String generateTestFile(int lineCount) {
    StringBuilder content = new StringBuilder();
    content.append("package PerformanceTest;\n\n");

    for (int i = 0; i < lineCount / 10; i++) {
        content.append(String.format("part def Part%d {\n", i));
        content.append("    attribute id : Integer;\n");
        content.append("    attribute name : String;\n");
        content.append("    attribute value : Real;\n");
        content.append("}\n\n");
    }

    return content.toString();
}
```

### 测试用例13: 并发性能测试

#### 测试代码

```java
@Test
public void testConcurrentPerformance() throws InterruptedException {
    int threadCount = 10;
    int tasksPerThread = 5;
    String testContent = generateTestFile(1000);

    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    CountDownLatch latch = new CountDownLatch(threadCount);
    List<Future<ValidationResult>> futures = new ArrayList<>();

    long startTime = System.currentTimeMillis();

    // 提交并发任务
    for (int i = 0; i < threadCount; i++) {
        final int threadId = i;
        Future<ValidationResult> future = executor.submit(() -> {
            try {
                List<ValidationResult> results = new ArrayList<>();
                for (int j = 0; j < tasksPerThread; j++) {
                    String content = testContent + String.format("\n// Thread %d, Task %d", threadId, j);
                    ValidationResult result = validator.validateContent(content,
                                                            String.format("concurrent_%d_%d", threadId, j));
                    results.add(result);
                }
                return results.get(0); // 返回第一个结果作为代表
            } finally {
                latch.countDown();
            }
        });
        futures.add(future);
    }

    // 等待所有任务完成
    latch.await(30, TimeUnit.SECONDS);

    long endTime = System.currentTimeMillis();
    long totalTime = endTime - startTime;

    // 验证结果
    for (Future<ValidationResult> future : futures) {
        ValidationResult result = future.get();
        assertTrue("并发验证应该成功", result.isSuccess());
    }

    // 性能验证
    double avgTimePerTask = (double) totalTime / (threadCount * tasksPerThread);
    assertTrue("并发处理平均时间应该合理", avgTimePerTask < 1000); // 每个任务1秒内

    executor.shutdown();
}
```

## 集成测试

### 测试用例14: CLI集成测试

#### 测试代码

```java
@Test
public void testCLIIntegration() throws IOException, InterruptedException {
    // 创建测试文件
    Path testFile = Files.createTempFile("test_cli", ".sysml");
    String content = """
        package CLITest;

        part def TestPart {
            attribute value : Real;
            attribute name : String;
        }
        """;
    Files.writeString(testFile, content);

    try {
        // 测试基本CLI命令
        ProcessBuilder pb = new ProcessBuilder(
            "java", "-jar",
            System.getProperty("user.dir") + "/target/sysml-v2-validator-1.0.0.jar",
            testFile.toString()
        );

        Process process = pb.start();
        int exitCode = process.waitFor();

        assertEquals("CLI应该成功执行", 0, exitCode);

        // 验证输出
        String output = new String(process.getInputStream().readAllBytes());
        assertTrue("输出应该包含成功信息", output.contains("✅") || output.contains("验证通过"));

    } finally {
        Files.deleteIfExists(testFile);
    }
}
```

### 测试用例15: 文件I/O集成测试

#### 测试代码

```java
@Test
public void testFileIOIntegration() throws IOException {
    // 创建临时目录
    Path tempDir = Files.createTempDirectory("sysml_test");

    try {
        // 创建多个测试文件
        List<Path> testFiles = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            Path file = tempDir.resolve("test" + i + ".sysml");
            String content = String.format("""
                package FileTest%d;

                part def TestPart%d {
                    attribute id : Integer;
                    attribute name : String;
                }
                """, i, i);

            Files.writeString(file, content);
            testFiles.add(file);
        }

        // 测试批量验证
        int successCount = 0;
        for (Path file : testFiles) {
            ValidationResult result = validator.validateFile(file.toString());
            if (result.isSuccess()) {
                successCount++;
            }
        }

        assertEquals("所有文件应该验证成功", testFiles.size(), successCount);

    } finally {
        // 清理临时文件
        Files.walk(tempDir)
            .sorted(Comparator.reverseOrder())
            .forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    // 忽略删除错误
                }
            });
    }
}
```

### 测试用例16: 系统库集成测试

#### 测试代码

```java
@Test
public void testSystemLibraryIntegration() {
    // 测试所有标准系统类型
    String[] standardTypes = {
        "Boolean", "String", "Real", "Integer", "Natural", "Positive",
        "Complex", "Rational", "DataValue", "ScalarValue"
    };

    for (String type : standardTypes) {
        String content = String.format("""
            package SystemLibraryTest;

            part def TestPart {
                attribute value : %s;
            }
            """, type);

        ValidationResult result = validator.validateContent(content, "system_lib_test_" + type);
        assertTrue("标准类型 " + type + " 应该被识别", result.isSuccess());

        if (!result.isSuccess()) {
            System.out.println("类型 " + type + " 验证失败:");
            result.getErrorReporter().getErrors().forEach(error ->
                System.out.println("  " + error.getMessage()));
        }
    }

    // 测试系统库加载状态
    SystemLibraryLoader loader = validator.getParser().getSystemLibraryLoader();
    assertTrue("系统库应该已初始化", loader.isInitialized());
    assertTrue("应该包含足够的类型", loader.getTypeCount() >= 30);

    // 验证具体类型存在
    for (String type : standardTypes) {
        assertTrue("应该包含类型: " + type, loader.hasType(type));
    }
}
```

## 测试覆盖率分析

### 覆盖率目标

| 测试类型 | 目标覆盖率 | 当前覆盖率 | 改进措施 |
|----------|------------|------------|----------|
| **行覆盖率** | 85% | 75% | 补充边界测试 |
| **分支覆盖率** | 80% | 70% | 增加条件测试 |
| **方法覆盖率** | 90% | 85% | 补充私有方法测试 |
| **类覆盖率** | 95% | 90% | 补充工具类测试 |

### 覆盖率报告生成

#### Maven配置

```xml
<!-- 在pom.xml中添加Jacoco插件 -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.8</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

#### 生成覆盖率报告

```bash
# 运行测试并生成覆盖率报告
mvn clean test jacoco:report

# 查看报告
open target/site/jacoco/index.html
```

### 覆盖率分析脚本

```bash
#!/bin/bash
# analyze_coverage.sh

REPORT_DIR="target/site/jacoco"
COVERAGE_FILE="$REPORT_DIR/jacoco.csv"

if [ ! -f "$COVERAGE_FILE" ]; then
    echo "覆盖率报告不存在，请先运行: mvn clean test jacoco:report"
    exit 1
fi

echo "=== 测试覆盖率分析 ==="
echo ""

# 提取总体覆盖率
total_coverage=$(grep "TOTAL" "$COVERAGE_FILE" | cut -d',' -f9 | sed 's/%//')
echo "总体覆盖率: ${total_coverage}%"

# 提取行覆盖率
line_coverage=$(grep "TOTAL" "$COVERAGE_FILE" | cut -d',' -f5 | sed 's/%//')
echo "行覆盖率: ${line_coverage}%"

# 提取分支覆盖率
branch_coverage=$(grep "TOTAL" "$COVERAGE_FILE" | cut -d',' -f7 | sed 's/%//')
echo "分支覆盖率: ${branch_coverage}%"

echo ""

# 分析低覆盖率文件
echo "=== 低覆盖率文件 (< 70%) ==="
while IFS=',' read -r class missed_lines covered_lines line_coverage missed_branches covered_branches branch_coverage; do
    class_name=$(echo "$class" | sed 's/\//./g')
    line_cov_num=$(echo "$line_coverage" | sed 's/%//')

    if (( $(echo "$line_cov_num < 70" | bc -l) )); then
        echo "$class_name: ${line_coverage}%"
    fi
done < <(tail -n +2 "$COVERAGE_FILE")

echo ""
echo "详细报告: $REPORT_DIR/index.html"
```

## 测试最佳实践

### 1. 测试命名规范

```java
// 好的测试命名
@Test
public void testValidatePartDefinitionWithValidAttributes() {
    // 测试有效的Part定义和属性
}

@Test
public void testDetectUndefinedTypeWithSuggestion() {
    // 测试未定义类型检测和建议功能
}

@Test
public void testPerformanceLargeFileParsingUnderTimeLimit() {
    // 测试大文件解析性能
}

// 避免的命名
@Test
public void test1() { }  // 不清晰
@Test
public void testValidation() { }  // 太宽泛
@Test
public void testPartDefinition() { }  // 不够具体
```

### 2. 测试数据管理

#### 使用测试数据构建器

```java
public class SysMLTestBuilder {
    private StringBuilder content = new StringBuilder();

    public static SysMLTestBuilder create() {
        return new SysMLTestBuilder();
    }

    public SysMLTestBuilder withPackage(String packageName) {
        content.append("package ").append(packageName).append(";\n\n");
        return this;
    }

    public SysMLTestBuilder addPartDef(String partName, Consumer<PartBuilder> config) {
        PartBuilder builder = new PartBuilder(partName);
        config.accept(builder);
        content.append(builder.build()).append("\n\n");
        return this;
    }

    public String build() {
        return content.toString();
    }

    public static class PartBuilder {
        private final String partName;
        private final StringBuilder content = new StringBuilder();
        private final List<String> attributes = new ArrayList<>();

        public PartBuilder(String partName) {
            this.partName = partName;
            content.append("part def ").append(partName).append(" {\n");
        }

        public PartBuilder withAttribute(String name, String type) {
            attributes.add("    attribute " + name + " : " + type + ";");
            return this;
        }

        public String build() {
            attributes.forEach(attr -> content.append(attr).append("\n"));
            content.append("}");
            return content.toString();
        }
    }
}

// 使用示例
@Test
public void testComplexModelValidation() {
    String sysmlContent = SysMLTestBuilder.create()
        .withPackage("TestPackage")
        .addPartDef("TestPart", builder -> builder
            .withAttribute("id", "Integer")
            .withAttribute("name", "String")
            .withAttribute("value", "Real"))
        .addPartDef("ExtendedPart", builder -> builder
            .withAttribute("extra", "Boolean"))
        .build();

    ValidationResult result = validator.validateContent(sysmlContent, "complex_test");
    assertTrue(result.isSuccess());
}
```

### 3. 测试断言最佳实践

#### 使用自定义断言

```java
public class SysMLAssertions {
    public static void assertValidationSuccess(ValidationResult result) {
        assertTrue("验证应该成功", result.isSuccess());
        assertFalse("不应该有错误", result.getErrorReporter().hasErrors());
    }

    public static void assertValidationError(ValidationResult result, String expectedError) {
        assertFalse("验证应该失败", result.isSuccess());
        assertTrue("应该包含错误: " + expectedError,
                  result.getErrorReporter().getErrors().stream()
                      .anyMatch(error -> error.getMessage().contains(expectedError)));
    }

    public static void assertPerformanceUnderLimit(long executionTime, long limitMs) {
        assertTrue("执行时间 " + executionTime + "ms 应该小于 " + limitMs + "ms",
                  executionTime < limitMs);
    }

    public static void assertSystemTypeLoaded(SystemLibraryLoader loader, String typeName) {
        assertTrue("系统类型 " + typeName + " 应该已加载", loader.hasType(typeName));
    }
}

// 使用示例
@Test
public void testCustomAssertions() {
    String content = "package Test; part def TestPart { attribute value : Real; }";
    ValidationResult result = validator.validateContent(content, "test");

    SysMLAssertions.assertValidationSuccess(result);
    SysMLAssertions.assertSystemTypeLoaded(validator.getParser().getSystemLibraryLoader(), "Real");
}
```

### 4. 测试环境配置

#### 测试配置文件

```properties
# test-application.properties
validator.test.timeout=5000
validator.test.memory.limit=512m
validator.test.performance.threshold=1000

validator.test.files.dir=src/test/resources
validator.test.temp.dir=/tmp/sysml-test
```

#### 测试基类

```java
@TestMethodOrder(OrderAnnotation.class)
public abstract class BaseSysMLTest {
    protected static SysMLValidator validator;
    protected static SystemLibraryLoader systemLibrary;

    @BeforeAll
    static void setUpClass() {
        validator = new SysMLValidator();
        systemLibrary = validator.getParser().getSystemLibraryLoader();

        // 确保系统库已加载
        if (!systemLibrary.isInitialized()) {
            systemLibrary.loadSystemLibraries();
        }
    }

    @BeforeEach
    void setUp() {
        // 每个测试前的清理工作
        validator.getErrorReporter().clear();
    }

    protected String createTestFile(String packageName, String... definitions) {
        StringBuilder content = new StringBuilder();
        content.append("package ").append(packageName).append(";\n\n");

        for (String definition : definitions) {
            content.append(definition).append("\n\n");
        }

        return content.toString();
    }

    protected void assertPerformance(Runnable operation, long maxTimeMs) {
        long startTime = System.currentTimeMillis();
        operation.run();
        long endTime = System.currentTimeMillis();

        long executionTime = endTime - startTime;
        assertTrue("操作应该在 " + maxTimeMs + "ms 内完成，实际用时: " + executionTime + "ms",
                  executionTime <= maxTimeMs);
    }
}
```

### 5. 持续集成测试

#### 测试套件分类

```java
@Suite
@SelectClasses({
    // 快速测试套件
    FastValidationTest.class,
    BasicSyntaxTest.class,
    TypeSystemTest.class,
})
@Tag("fast")
public class FastTestSuite {
}

@Suite
@SelectClasses({
    // 完整测试套件
    FastTestSuite.class,
    PerformanceTest.class,
    IntegrationTest.class,
    BoundaryTest.class,
})
@Tag("full")
public class FullTestSuite {
}

@Suite
@SelectClasses({
    // 性能测试套件
    StartupPerformanceTest.class,
    ParsingPerformanceTest.class,
    MemoryUsageTest.class,
    ConcurrencyTest.class,
})
@Tag("performance")
public class PerformanceTestSuite {
}
```

#### CI配置

```yaml
# .github/workflows/test.yml
name: Test Suite

on: [push, pull_request]

jobs:
  fast-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run fast tests
        run: mvn test -Dgroups=fast

  full-tests:
    runs-on: ubuntu-latest
    needs: fast-tests
    if: github.ref == 'refs/heads/main' || github.event_name == 'pull_request'
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Run full tests
        run: mvn test
      - name: Generate coverage report
        run: mvn jacoco:report
      - name: Upload coverage
        uses: codecov/codecov-action@v3
```

### 6. 测试报告和分析

#### 自定义测试报告

```java
public class TestReportGenerator {
    public static void generateReport(List<TestResult> results, String outputPath) throws IOException {
        StringBuilder report = new StringBuilder();
        report.append("# SysML v2 Validator 测试报告\n\n");
        report.append("生成时间: ").append(new Date()).append("\n\n");

        // 统计信息
        long totalTests = results.size();
        long passedTests = results.stream().filter(TestResult::isPassed).count();
        long failedTests = totalTests - passedTests;
        double passRate = (double) passedTests / totalTests * 100;

        report.append("## 测试统计\n\n");
        report.append("| 指标 | 数值 |\n");
        report.append("|------|------|\n");
        report.append("| 总测试数 | ").append(totalTests).append(" |\n");
        report.append("| 通过测试 | ").append(passedTests).append(" |\n");
        report.append("| 失败测试 | ").append(failedTests).append(" |\n");
        report.append("| 通过率 | ").append(String.format("%.2f%%", passRate)).append(" |\n\n");

        // 分类统计
        Map<String, List<TestResult>> byCategory = results.stream()
            .collect(Collectors.groupingBy(TestResult::getCategory));

        report.append("## 分类测试结果\n\n");
        byCategory.forEach((category, categoryResults) -> {
            long categoryPassed = categoryResults.stream().filter(TestResult::isPassed).count();
            double categoryPassRate = (double) categoryPassed / categoryResults.size() * 100;

            report.append("### ").append(category).append("\n");
            report.append("- 测试数: ").append(categoryResults.size()).append("\n");
            report.append("- 通过数: ").append(categoryPassed).append("\n");
            report.append("- 通过率: ").append(String.format("%.2f%%", categoryPassRate)).append("\n\n");
        });

        // 失败测试详情
        List<TestResult> failedTestResults = results.stream()
            .filter(result -> !result.isPassed())
            .collect(Collectors.toList());

        if (!failedTestResults.isEmpty()) {
            report.append("## 失败测试详情\n\n");
            failedTestResults.forEach(result -> {
                report.append("### ").append(result.getTestName()).append("\n");
                report.append("**类别**: ").append(result.getCategory()).append("\n");
                report.append("**错误**: ").append(result.getErrorMessage()).append("\n\n");
            });
        }

        // 写入文件
        Files.writeString(Paths.get(outputPath), report.toString());
    }
}
```

---

这份测试用例和边界条件覆盖文档为SysML v2验证器提供了全面的测试策略，涵盖了从基础功能到极端场景的各种测试情况，确保验证器的可靠性和稳定性。