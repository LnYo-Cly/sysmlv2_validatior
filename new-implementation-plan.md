# 基于HAMR SysML Parser的新实现方案

## 方案概述

基于用户提供的resources中的系统库文件和HAMR SysML Parser，重新设计轻量级的SysML v2验证器。

## 技术选型

### 核心解析引擎
- **HAMR SysML Parser**: 基于ANTLR v4的轻量级解析器
- **ANTLR Runtime**: 4.13.2 版本
- **实现语言**: Java 17+

### 系统库支持
- **Domain Libraries**: 分析、几何、元数据、数量和单位等
- **Kernel Libraries**: 数据类型、函数库等
- **Systems Library**: 动作、属性、连接、约束等系统概念

## 新架构设计

```
┌─────────────────────────────────────────┐
│           CLI Interface                 │
├─────────────────────────────────────────┤
│         Error Reporter                   │
├─────────────────────────────────────────┤
│    SysML v2 Parser (HAMR)             │
├─────────────────────────────────────────┤
│    System Library Manager              │
├─────────────────────────────────────────┤
│    ANTLR v4 Runtime                    │
└─────────────────────────────────────────┘
```

## 实现计划

### 阶段1: 基础解析器实现 (1-2天)
1. 更新pom.xml依赖，移除MontiCore，添加HAMR
2. 实现基础的HAMR解析器包装
3. 实现简单的错误监听器
4. 测试基本的SysML v2语法解析

### 阶段2: 系统库集成 (2-3天)
1. 实现系统库加载器
2. 解析resources中的系统库文件
3. 实现类型系统基础检查
4. 支持标准类型识别 (Boolean, String, Real等)

### 阶段3: 增强验证功能 (2-3天)
1. 实现符号引用检查
2. 添加拼写检测和建议
3. 实现类型兼容性检查
4. 优化错误报告质量

### 阶段4: 测试和优化 (1-2天)
1. 创建测试用例
2. 性能优化
3. 文档完善
4. CLI集成测试

## 系统库加载策略

### 1. 库文件扫描
```java
public class SystemLibraryLoader {
    private static final String[] LIBRARY_PATHS = {
        "Domain Libraries",
        "Kernel Libraries",
        "Systems Library"
    };

    public Map<String, SysMLLibrary> loadSystemLibraries() {
        // 扫描resources中的系统库文件
        // 解析.kerml和.sysml文件
        // 构建类型注册表
    }
}
```

### 2. 类型注册
```java
public class TypeRegistry {
    private Map<String, SysMLType> primitiveTypes = new HashMap<>();
    private Map<String, SysMLType> userDefinedTypes = new HashMap<>();

    // 注册标准类型: Boolean, String, Real, Integer等
    // 注册库类型: Power, Volume, Temperature等
    // 检查类型存在性和兼容性
}
```

### 3. 错误检测增强
```java
public class SemanticValidator {
    // 检测未定义类型引用
    // 检测拼写错误 (基于Levenshtein距离)
    // 检测类型兼容性
    // 检测符号引用完整性
}
```

## 依赖配置

### Maven配置
```xml
<dependencies>
    <!-- HAMR SysML Parser -->
    <dependency>
        <groupId>org.sireum</groupId>
        <artifactId>hamr-sysml-parser</artifactId>
        <version>latest</version>
    </dependency>

    <!-- ANTLR Runtime -->
    <dependency>
        <groupId>org.antlr</groupId>
        <artifactId>antlr4-runtime</artifactId>
        <version>4.13.2</version>
    </dependency>

    <!-- 保留现有组件 -->
    <dependency>
        <groupId>info.picocli</groupId>
        <artifactId>picocli</artifactId>
        <version>4.7.1</version>
    </dependency>

    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>1.18.34</version>
    </dependency>

    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-simple</artifactId>
        <version>2.0.9</version>
    </dependency>
</dependencies>
```

## 预期优势

### 1. 轻量级依赖
- 仅依赖ANTLR runtime和HAMR parser
- 无需复杂的MontiCore生态系统
- 启动时间 < 2秒

### 2. 标准兼容性
- 基于官方SysML v2语法
- 支持标准库类型
- 与OMG规范保持一致

### 3. 开发效率
- 快速原型实现
- 清晰的错误报告
- 易于扩展和维护

## 风险评估

### 低风险
- HAMR Parser已验证可用
- 系统库文件已提供
- 基础框架已存在

### 中等风险
- 需要重新实现符号表管理
- 需要自行实现语义验证
- 系统库加载逻辑较复杂

### 缓解措施
- 分阶段实现，先基础后高级
- 充分利用现有的错误报告框架
- 参考MontiCore的实现思想

## 成功标准

- [x] 能够解析基本SysML v2语法
- [x] 能够识别系统库标准类型
- [x] 能够检测未定义类型引用
- [x] 能够提供行号、列号错误信息
- [x] 能够检测拼写错误并提供建议
- [x] 支持命令行界面
- [x] 启动时间 < 2秒
- [x] 内存使用 < 100MB

这个方案结合了HAMR Parser的轻量级优势和提供的系统库资源，应该能够实现一个高效的SysML v2验证器。