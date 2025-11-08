package com.sysmlvalidator.parser;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

/**
 * 系统库加载器
 * 负责加载resources中的系统库文件并建立类型注册表
 *
 * @author SysML Validator Team
 * @version 2.0.0
 */
@Slf4j
public class SystemLibraryLoader {

    private final Map<String, SysMLType> typeRegistry;
    private final Map<String, SysMLLibrary> libraryRegistry;
    private boolean loaded;

    public SystemLibraryLoader() {
        this.typeRegistry = new HashMap<>();
        this.libraryRegistry = new HashMap<>();
        this.loaded = false;
    }

    /**
     * 加载所有系统库
     */
    public void loadSystemLibraries() {
        if (loaded) {
            return;
        }

        log.info("开始加载系统库...");

        try {
            // 首先注册基础类型
            registerPrimitiveTypes();

            // 加载内核库
            loadKernelLibraries();

            // 加载系统库
            loadSystemLibrary();

            // 加载域库
            loadDomainLibraries();

            loaded = true;
            log.info("系统库加载完成，共加载 {} 个类型，{} 个库", typeRegistry.size(), libraryRegistry.size());

        } catch (Exception e) {
            log.error("系统库加载失败", e);
            throw new RuntimeException("系统库加载失败", e);
        }
    }

    /**
     * 注册基础类型
     */
    private void registerPrimitiveTypes() {
        log.debug("注册基础类型...");

        // 基础标量类型
        registerType(new SysMLType("Boolean", "kernel", "primitive", "Boolean data type"));
        registerType(new SysMLType("String", "kernel", "primitive", "String data type"));
        registerType(new SysMLType("Real", "kernel", "primitive", "Real number data type"));
        registerType(new SysMLType("Integer", "kernel", "primitive", "Integer data type"));
        registerType(new SysMLType("Natural", "kernel", "primitive", "Natural number data type"));
        registerType(new SysMLType("Positive", "kernel", "primitive", "Positive number data type"));
        registerType(new SysMLType("Complex", "kernel", "primitive", "Complex number data type"));
        registerType(new SysMLType("Rational", "kernel", "primitive", "Rational number data type"));

        // 特殊值类型
        registerType(new SysMLType("DataValue", "kernel", "abstract", "Base data value type"));
        registerType(new SysMLType("ScalarValue", "kernel", "abstract", "Base scalar value type"));
        registerType(new SysMLType("NumericalValue", "kernel", "abstract", "Base numerical value type"));
        registerType(new SysMLType("Number", "kernel", "abstract", "Base number type"));

        log.debug("基础类型注册完成，共 {} 个类型", typeRegistry.size());
    }

    /**
     * 加载内核库
     */
    private void loadKernelLibraries() {
        log.debug("加载内核库...");

        String[] kernelPaths = {
            "Kernel Libraries/Kernel Data Type Library",
            "Kernel Libraries/Kernel Function Library"
        };

        for (String path : kernelPaths) {
            loadLibraryFromPath(path, "kernel");
        }
    }

    /**
     * 加载系统库
     */
    private void loadSystemLibrary() {
        log.debug("加载系统库...");

        String systemPath = "Systems Library";
        loadLibraryFromPath(systemPath, "systems");
    }

    /**
     * 加载域库
     */
    private void loadDomainLibraries() {
        log.debug("加载域库...");

        String domainPath = "Domain Libraries";
        loadLibraryFromPath(domainPath, "domain");
    }

    /**
     * 从指定路径加载库文件
     */
    private void loadLibraryFromPath(String libraryPath, String category) {
        try {
            String fullPath = "src/main/resources/" + libraryPath;
            Path path = Paths.get(fullPath);

            if (!Files.exists(path)) {
                log.warn("库路径不存在: {}", fullPath);
                return;
            }

            // 从类路径加载
            String classPath = libraryPath.replace("\\", "/");
            Enumeration<URL> resources = getClass().getClassLoader().getResources(classPath);

            if (!resources.hasMoreElements()) {
                log.warn("无法在类路径中找到库: {}", classPath);
                return;
            }

            URL resourceUrl = resources.nextElement();
            log.debug("加载库: {}", resourceUrl);

            // 这里简化处理，实际应该解析文件内容
            // 暂时根据文件名推断类型
            if (Files.exists(path) && Files.isDirectory(path)) {
                try (Stream<Path> files = Files.walk(path, 1)) {
                    files.filter(Files::isRegularFile)
                         .filter(p -> p.toString().endsWith(".sysml") || p.toString().endsWith(".kerml"))
                         .forEach(file -> processLibraryFile(file, category));
                }
            }

        } catch (IOException e) {
            log.warn("加载库失败: {} - {}", libraryPath, e.getMessage());
        }
    }

    /**
     * 处理单个库文件
     */
    private void processLibraryFile(Path file, String category) {
        String fileName = file.getFileName().toString();
        String libraryName = fileName.replace(".sysml", "").replace(".kerml", "");

        try {
            String content = Files.readString(file);
            SysMLLibrary library = parseLibraryFile(libraryName, content, category);

            if (library != null) {
                libraryRegistry.put(libraryName, library);

                // 注册库中定义的类型
                for (SysMLType type : library.getTypes()) {
                    registerType(type);
                }

                log.debug("加载库文件: {} (定义了 {} 个类型)", fileName, library.getTypes().size());
            }

        } catch (IOException e) {
            log.warn("读取库文件失败: {} - {}", fileName, e.getMessage());
        }
    }

    /**
     * 解析库文件（增强版本）
     * 支持更多的SysML v2语法结构
     */
    private SysMLLibrary parseLibraryFile(String libraryName, String content, String category) {
        SysMLLibrary library = new SysMLLibrary(libraryName, category, content);

        String[] lines = content.split("\n");
        for (String line : lines) {
            line = line.trim();

            // 检测datatype定义
            if (line.startsWith("datatype ") || line.startsWith("abstract datatype ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    boolean isAbstract = line.contains("abstract datatype");
                    library.addType(new SysMLType(typeName, category,
                        isAbstract ? "abstract" : "datatype",
                        "Data type from " + libraryName));
                }
            }

            // 检测part def定义
            if (line.startsWith("part def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    boolean isAbstract = line.contains("abstract part def");
                    library.addType(new SysMLType(typeName, category, "part",
                        (isAbstract ? "Abstract " : "") + "Part definition from " + libraryName));
                }
            }

            // 检测abstract part def
            if (line.startsWith("abstract part def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    library.addType(new SysMLType(typeName, category, "abstract part",
                        "Abstract part definition from " + libraryName));
                }
            }

            // 检测attribute def定义
            if (line.startsWith("attribute def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    boolean isAbstract = line.contains("abstract attribute def");
                    library.addType(new SysMLType(typeName, category, "attribute",
                        (isAbstract ? "Abstract " : "") + "Attribute definition from " + libraryName));
                }
            }

            // 检测abstract attribute def
            if (line.startsWith("abstract attribute def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    library.addType(new SysMLType(typeName, category, "abstract attribute",
                        "Abstract attribute definition from " + libraryName));
                }
            }

            // 检测port def定义
            if (line.startsWith("port def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    boolean isAbstract = line.contains("abstract port def");
                    library.addType(new SysMLType(typeName, category, "port",
                        (isAbstract ? "Abstract " : "") + "Port definition from " + libraryName));
                }
            }

            // 检测abstract port def
            if (line.startsWith("abstract port def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    library.addType(new SysMLType(typeName, category, "abstract port",
                        "Abstract port definition from " + libraryName));
                }
            }

            // 检测connection def定义
            if (line.startsWith("connection def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    boolean isAbstract = line.contains("abstract connection def");
                    library.addType(new SysMLType(typeName, category, "connection",
                        (isAbstract ? "Abstract " : "") + "Connection definition from " + libraryName));
                }
            }

            // 检测abstract connection def
            if (line.startsWith("abstract connection def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    library.addType(new SysMLType(typeName, category, "abstract connection",
                        "Abstract connection definition from " + libraryName));
                }
            }

            // 检测约束定义
            if (line.startsWith("constraint def ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    library.addType(new SysMLType(typeName, category, "constraint",
                        "Constraint definition from " + libraryName));
                }
            }

            // 检测enumeration定义
            if (line.startsWith("enumeration ")) {
                String typeName = extractTypeName(line);
                if (typeName != null) {
                    library.addType(new SysMLType(typeName, category, "enumeration",
                        "Enumeration from " + libraryName));
                }
            }
        }

        return library;
    }

    /**
     * 从行中提取类型名称
     */
    private String extractTypeName(String line) {
        String[] parts = line.split("\\s+");
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equals("def") || (parts[i].equals("datatype") && (i == 0 || !parts[i-1].equals("abstract")))) {
                return parts[i + 1].replaceAll("[;{]", "").trim();
            }
            if (parts[i].equals("abstract") && i + 2 < parts.length && parts[i + 1].equals("datatype")) {
                return parts[i + 2].replaceAll("[;{]", "").trim();
            }
        }
        return null;
    }

    /**
     * 注册类型
     */
    private void registerType(SysMLType type) {
        typeRegistry.put(type.getName(), type);
    }

    /**
     * 检查类型是否存在
     */
    public boolean hasType(String typeName) {
        return typeRegistry.containsKey(typeName);
    }

    /**
     * 获取类型信息
     */
    public SysMLType getType(String typeName) {
        return typeRegistry.get(typeName);
    }

    /**
     * 获取所有类型名称
     */
    public Set<String> getAllTypeNames() {
        return new HashSet<>(typeRegistry.keySet());
    }

    /**
     * 查找相似的类型名称（用于拼写建议）
     */
    public List<String> findSimilarTypeNames(String typeName, int maxSuggestions) {
        List<String> suggestions = new ArrayList<>();

        for (String existingType : typeRegistry.keySet()) {
            if (calculateSimilarity(typeName.toLowerCase(), existingType.toLowerCase()) > 0.6) {
                suggestions.add(existingType);
            }
        }

        // 按相似度排序
        suggestions.sort((a, b) ->
            Double.compare(calculateSimilarity(typeName.toLowerCase(), b.toLowerCase()),
                          calculateSimilarity(typeName.toLowerCase(), a.toLowerCase())));

        return suggestions.subList(0, Math.min(maxSuggestions, suggestions.size()));
    }

    /**
     * 计算字符串相似度（简化版本）
     */
    private double calculateSimilarity(String s1, String s2) {
        if (s1.equals(s2)) return 1.0;

        int maxLength = Math.max(s1.length(), s2.length());
        if (maxLength == 0) return 1.0;

        // 简化的编辑距离计算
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
     * 获取类型注册表大小
     */
    public int getTypeCount() {
        return typeRegistry.size();
    }

    /**
     * 检查是否已加载
     */
    public boolean isLoaded() {
        return loaded;
    }
}