package com.sysmlvalidator.parser;

import com.sysmlvalidator.error.ErrorReporter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量级SysML v2解析器
 * 基于正则表达式和字符串处理实现基础的语法分析和错误检测
 * 适用于MVP阶段的快速原型开发
 *
 * @author SysML Validator Team
 * @version 2.1.0
 */
@Slf4j
public class LightweightSysMLParser {

    private final ErrorReporter errorReporter;
    private final SystemLibraryLoader systemLibraryLoader;
    private final String sourceName;
    private boolean initialized;

    // SysML v2关键字
    private static final String[] SYSML_KEYWORDS = {
        "package", "import", "part", "def", "abstract", "redefines", "specializes",
        "attribute", "port", "connection", "binding", "flow", "state", "transition",
        "action", "do", "entry", "exit", "if", "then", "else", "for", "while",
        "ref", "val", "var", "const", "return", "break", "continue",
        "datatype", "enumeration", "alias", "private", "public", "abstract"
    };

    // 标准类型
    private static final String[] STANDARD_TYPES = {
        "Boolean", "String", "Real", "Integer", "Natural", "Positive",
        "Complex", "Rational", "DataValue", "ScalarValue", "NumericalValue", "Number"
    };

    // 常用模式
    private static final Pattern PACKAGE_PATTERN = Pattern.compile("^\\s*package\\s+([A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)*)\\s*\\{?");
    private static final Pattern PART_DEF_PATTERN = Pattern.compile("^\\s*(abstract\\s+)?part\\s+def\\s+([A-Za-z][A-Za-z0-9_]*)");
    private static final Pattern ATTRIBUTE_DEF_PATTERN = Pattern.compile("^\\s*(abstract\\s+)?attribute\\s+def\\s+([A-Za-z][A-Za-z0-9_]*)");
    private static final Pattern PORT_DEF_PATTERN = Pattern.compile("^\\s*(abstract\\s+)?port\\s+def\\s+([A-Za-z][A-Za-z0-9_]*)");
    private static final Pattern TYPE_REFERENCE_PATTERN = Pattern.compile(":\\s*([A-Za-z][A-Za-z0-9_]*(?:\\[[^\\]]*\\])?)");
    private static final Pattern BRACE_PATTERN = Pattern.compile("[{}]");
    private static final Pattern SEMICOLON_PATTERN = Pattern.compile(";");

    public LightweightSysMLParser(String sourceName) {
        this.sourceName = sourceName;
        this.errorReporter = new ErrorReporter();
        this.systemLibraryLoader = new SystemLibraryLoader();
        this.initialized = false;
    }

    /**
     * 初始化解析器
     */
    public void initialize() {
        if (initialized) {
            return;
        }

        log.info("初始化轻量级SysML v2解析器...");

        try {
            // 加载系统库
            systemLibraryLoader.loadSystemLibraries();

            initialized = true;
            log.info("轻量级SysML解析器初始化完成");

        } catch (Exception e) {
            log.error("解析器初始化失败", e);
            errorReporter.addError("解析器初始化失败: " + e.getMessage(), 0, 0, "PARSER_INIT_FAILED");
            throw new RuntimeException("解析器初始化失败", e);
        }
    }

    /**
     * 解析SysML v2内容
     */
    public ParseResult parseContent(String content) {
        if (!initialized) {
            initialize();
        }

        log.debug("开始解析内容，长度: {} 字符", content.length());
        errorReporter.clear();

        long startTime = System.currentTimeMillis();

        try {
            String[] lines = content.split("\n");
            List<TypeUsage> typeUsages = new ArrayList<>();
            List<SymbolReference> symbolReferences = new ArrayList<>();
            List<UndefinedReference> undefinedReferences = new ArrayList<>();

            int braceCount = 0;
            boolean inPackage = false;
            String currentPackage = "";

            for (int lineNum = 0; lineNum < lines.length; lineNum++) {
                String originalLine = lines[lineNum];
                String line = originalLine.trim();
                if (line.isEmpty() || line.startsWith("//")) {
                    continue;
                }

                // 检查包声明
                Matcher packageMatcher = PACKAGE_PATTERN.matcher(line);
                if (packageMatcher.find()) {
                    currentPackage = packageMatcher.group(1);
                    inPackage = true;
                    continue;
                }

                // 检查大括号平衡
                Matcher braceMatcher = BRACE_PATTERN.matcher(line);
                while (braceMatcher.find()) {
                    if (braceMatcher.group().equals("{")) {
                        braceCount++;
                    } else if (braceMatcher.group().equals("}")) {
                        braceCount--;
                    }
                }

                // 检查分号使用
                if (line.contains(";") && !line.endsWith(";") && !line.contains("{")) {
                    errorReporter.addWarning("可能的语法错误: 第" + (lineNum + 1) + "行分号使用不当",
                                            lineNum + 1, 0, "SEMICOLON_WARNING");
                }

                // 检查part定义
                checkPartDefinition(originalLine, lineNum + 1, typeUsages, symbolReferences);

                // 检查attribute定义
                checkAttributeDefinition(originalLine, lineNum + 1, typeUsages, symbolReferences);

                // 检查port定义
                checkPortDefinition(originalLine, lineNum + 1, typeUsages, symbolReferences);

                // 检查类型引用（独立检查，处理未在def中定义的类型引用）
                checkTypeReferences(originalLine, lineNum + 1, typeUsages);
            }

            // 检查大括号平衡
            if (braceCount != 0) {
                if (braceCount > 0) {
                    errorReporter.addError("大括号不平衡: 缺少 " + braceCount + " 个 '}'",
                                         lines.length, 0, "BRACE_IMBALANCE");
                } else {
                    errorReporter.addError("大括号不平衡: 多出 " + (-braceCount) + " 个 '}'",
                                         lines.length, 0, "BRACE_IMBALANCE");
                }
            }

            // 检查未定义的类型引用
            checkUndefinedTypeReferences(typeUsages, undefinedReferences);

            boolean success = !errorReporter.hasErrors();
            long processingTime = System.currentTimeMillis() - startTime;

            log.info("轻量级解析完成: {} - {} (耗时: {}ms)", sourceName, success ? "成功" : "失败", processingTime);

            return new ParseResult(success, typeUsages, symbolReferences, undefinedReferences,
                                 errorReporter.getErrorStrings(), errorReporter.getWarningStrings());

        } catch (Exception e) {
            log.error("解析过程异常", e);
            errorReporter.addError("解析异常: " + e.getMessage(), 0, 0, "PARSE_EXCEPTION");
            return ParseResult.failed("解析异常: " + e.getMessage(), errorReporter.getErrorStrings());
        }
    }

    /**
     * 检查part定义
     */
    private void checkPartDefinition(String originalLine, int lineNumber, List<TypeUsage> typeUsages, List<SymbolReference> symbolReferences) {
        String line = originalLine.trim();
        Matcher matcher = PART_DEF_PATTERN.matcher(line);
        if (matcher.find()) {
            String partName = matcher.group(2);
            symbolReferences.add(new SymbolReference(partName, lineNumber, 0, "part definition"));

            // 检查part定义的类型引用
            checkTypeReferences(originalLine, lineNumber, typeUsages);
        }
    }

    /**
     * 检查attribute定义
     */
    private void checkAttributeDefinition(String originalLine, int lineNumber, List<TypeUsage> typeUsages, List<SymbolReference> symbolReferences) {
        String line = originalLine.trim();
        Matcher matcher = ATTRIBUTE_DEF_PATTERN.matcher(line);
        if (matcher.find()) {
            String attributeName = matcher.group(2);
            symbolReferences.add(new SymbolReference(attributeName, lineNumber, 0, "attribute definition"));

            // 检查attribute定义的类型引用
            checkTypeReferences(originalLine, lineNumber, typeUsages);
        }
    }

    /**
     * 检查port定义
     */
    private void checkPortDefinition(String originalLine, int lineNumber, List<TypeUsage> typeUsages, List<SymbolReference> symbolReferences) {
        String line = originalLine.trim();
        Matcher matcher = PORT_DEF_PATTERN.matcher(line);
        if (matcher.find()) {
            String portName = matcher.group(2);
            symbolReferences.add(new SymbolReference(portName, lineNumber, 0, "port definition"));

            // 检查port定义的类型引用
            checkTypeReferences(originalLine, lineNumber, typeUsages);
        }
    }

    /**
     * 检查类型引用
     */
    private void checkTypeReferences(String originalLine, int lineNumber, List<TypeUsage> typeUsages) {
        Matcher typeMatcher = TYPE_REFERENCE_PATTERN.matcher(originalLine);
        while (typeMatcher.find()) {
            String fullTypeRef = typeMatcher.group(1);
            String typeName = extractTypeName(fullTypeRef);

            if (typeName != null && !isKeyword(typeName)) {
                // 计算类型名在行中的精确位置
                int colonPos = typeMatcher.start();
                int typeNameStart = colonPos + 1; // 跳过冒号
                while (typeNameStart < originalLine.length() &&
                       Character.isWhitespace(originalLine.charAt(typeNameStart))) {
                    typeNameStart++;
                }

                boolean isSystemType = isStandardType(typeName) || systemLibraryLoader.hasType(typeName);
                typeUsages.add(new TypeUsage(typeName, lineNumber, typeNameStart, isSystemType));
            }
        }
    }

    /**
     * 从类型引用中提取类型名称
     */
    private String extractTypeName(String typeRef) {
        // 移除泛型参数
        String cleanType = typeRef.replaceAll("\\[.*?\\]", "").trim();

        // 处理限定名称
        String[] parts = cleanType.split("::");
        if (parts.length > 0) {
            return parts[parts.length - 1].trim();
        }

        return cleanType.trim();
    }

    /**
     * 检查是否为标准类型
     */
    private boolean isStandardType(String typeName) {
        for (String standardType : STANDARD_TYPES) {
            if (standardType.equals(typeName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查是否为关键字
     */
    private boolean isKeyword(String word) {
        for (String keyword : SYSML_KEYWORDS) {
            if (keyword.equals(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查未定义的类型引用
     */
    private void checkUndefinedTypeReferences(List<TypeUsage> typeUsages, List<UndefinedReference> undefinedReferences) {
        for (TypeUsage typeUsage : typeUsages) {
            String typeName = typeUsage.getTypeName();

            // 跳过已知的系统类型
            if (typeUsage.isSystemType()) {
                continue;
            }

            // 检查类型是否在系统库中定义
            if (!systemLibraryLoader.hasType(typeName)) {
                // 查找相似的类型名称
                List<String> suggestions = findSimilarTypeNames(typeName);

                UndefinedReference undefinedRef = new UndefinedReference(
                    typeName,
                    typeUsage.getLineNumber(),
                    typeUsage.getColumnNumber(),
                    "类型",
                    suggestions
                );

                undefinedReferences.add(undefinedRef);

                // 添加到错误报告器
                String message = undefinedRef.getFormattedMessage();
                errorReporter.addError(message, typeUsage.getLineNumber(), typeUsage.getColumnNumber(), "UNDEFINED_TYPE");
            }
        }
    }

    /**
     * 查找相似的类型名称
     */
    private List<String> findSimilarTypeNames(String typeName) {
        List<String> suggestions = new ArrayList<>();

        // 检查标准类型相似性
        for (String standardType : STANDARD_TYPES) {
            if (calculateSimilarity(typeName.toLowerCase(), standardType.toLowerCase()) > 0.6) {
                suggestions.add(standardType);
            }
        }

        // 检查系统库类型相似性
        for (String systemType : systemLibraryLoader.getAllTypeNames()) {
            if (calculateSimilarity(typeName.toLowerCase(), systemType.toLowerCase()) > 0.6) {
                if (!suggestions.contains(systemType)) {
                    suggestions.add(systemType);
                }
            }
        }

        return suggestions.subList(0, Math.min(3, suggestions.size()));
    }

    /**
     * 计算字符串相似度
     */
    private double calculateSimilarity(String s1, String s2) {
        if (s1.equals(s2)) return 1.0;
        int maxLength = Math.max(s1.length(), s2.length());
        if (maxLength == 0) return 1.0;
        int distance = calculateLevenshteinDistance(s1, s2);
        return 1.0 - (double) distance / maxLength;
    }

    /**
     * 计算Levenshtein距离
     */
    private int calculateLevenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= s2.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]);
                }
            }
        }
        return dp[s1.length()][s2.length()];
    }

    /**
     * 获取错误报告器
     */
    public ErrorReporter getErrorReporter() {
        return errorReporter;
    }

    /**
     * 获取系统库加载器
     */
    public SystemLibraryLoader getSystemLibraryLoader() {
        return systemLibraryLoader;
    }

    /**
     * 检查是否已初始化
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * 解析结果类
     */
    public static class ParseResult {
        private final boolean success;
        private final List<TypeUsage> typeUsages;
        private final List<SymbolReference> symbolReferences;
        private final List<UndefinedReference> undefinedReferences;
        private final List<String> errors;
        private final List<String> warnings;

        public ParseResult(boolean success, List<TypeUsage> typeUsages, List<SymbolReference> symbolReferences,
                          List<UndefinedReference> undefinedReferences, List<String> errors, List<String> warnings) {
            this.success = success;
            this.typeUsages = new ArrayList<>(typeUsages);
            this.symbolReferences = new ArrayList<>(symbolReferences);
            this.undefinedReferences = new ArrayList<>(undefinedReferences);
            this.errors = new ArrayList<>(errors);
            this.warnings = new ArrayList<>(warnings);
        }

        public static ParseResult success(List<TypeUsage> typeUsages, List<SymbolReference> symbolReferences,
                                         List<UndefinedReference> undefinedReferences, List<String> warnings) {
            return new ParseResult(true, typeUsages, symbolReferences, undefinedReferences, new ArrayList<>(), warnings);
        }

        public static ParseResult failed(String errorMessage, List<String> errors) {
            List<String> errorList = new ArrayList<>(errors);
            errorList.add(errorMessage);
            return new ParseResult(false, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), errorList, new ArrayList<>());
        }

        public boolean isSuccess() { return success; }
        public List<TypeUsage> getTypeUsages() { return new ArrayList<>(typeUsages); }
        public List<SymbolReference> getSymbolReferences() { return new ArrayList<>(symbolReferences); }
        public List<UndefinedReference> getUndefinedReferences() { return new ArrayList<>(undefinedReferences); }
        public List<String> getErrors() { return new ArrayList<>(errors); }
        public List<String> getWarnings() { return new ArrayList<>(warnings); }
        public boolean hasErrors() { return !errors.isEmpty(); }
        public boolean hasWarnings() { return !warnings.isEmpty(); }
    }

    /**
     * 类型使用信息
     */
    public static class TypeUsage {
        private final String typeName;
        private final int lineNumber;
        private final int columnNumber;
        private final boolean isSystemType;

        public TypeUsage(String typeName, int lineNumber, int columnNumber, boolean isSystemType) {
            this.typeName = typeName;
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.isSystemType = isSystemType;
        }

        public String getTypeName() { return typeName; }
        public int getLineNumber() { return lineNumber; }
        public int getColumnNumber() { return columnNumber; }
        public boolean isSystemType() { return isSystemType; }
    }

    /**
     * 符号引用信息
     */
    public static class SymbolReference {
        private final String name;
        private final int lineNumber;
        private final int columnNumber;
        private final String context;

        public SymbolReference(String name, int lineNumber, int columnNumber, String context) {
            this.name = name;
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.context = context;
        }

        public String getName() { return name; }
        public int getLineNumber() { return lineNumber; }
        public int getColumnNumber() { return columnNumber; }
        public String getContext() { return context; }
    }

    /**
     * 未定义引用
     */
    public static class UndefinedReference {
        private final String name;
        private final int lineNumber;
        private final int columnNumber;
        private final String referenceType;
        private final List<String> suggestions;

        public UndefinedReference(String name, int lineNumber, int columnNumber, String referenceType, List<String> suggestions) {
            this.name = name;
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.referenceType = referenceType;
            this.suggestions = new ArrayList<>(suggestions);
        }

        public String getName() { return name; }
        public int getLineNumber() { return lineNumber; }
        public int getColumnNumber() { return columnNumber; }
        public String getReferenceType() { return referenceType; }
        public List<String> getSuggestions() { return new ArrayList<>(suggestions); }

        public String getFormattedMessage() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("未定义的%s '%s' 在第%d行第%d列", referenceType, name, lineNumber, columnNumber));
            if (!suggestions.isEmpty()) {
                sb.append(", 建议使用: ").append(String.join(", ", suggestions));
            }
            return sb.toString();
        }
    }
}