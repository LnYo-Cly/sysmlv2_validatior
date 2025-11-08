package com.sysmlvalidator;

import com.sysmlvalidator.error.ErrorReporter;
import com.sysmlvalidator.error.ValidationException;
import com.sysmlvalidator.parser.LightweightSysMLParser;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * SysML v2验证器主类
 * 负责协调解析、符号表管理和验证流程
 * 集成MontiCore解析器进行语法和语义验证
 *
 * @author SysML Validator Team
 * @version 1.0.0
 * @Context7Reference: /monticore/sysmlv2
 */
@Slf4j
public class SysMLValidator {

    private final ErrorReporter errorReporter;
    private final LightweightSysMLParser parser;
    private boolean initialized;

    public SysMLValidator() {
        this.errorReporter = new ErrorReporter();
        this.parser = new LightweightSysMLParser("default");
        this.initialized = false;
    }

    /**
     * 初始化验证器
     */
    public void initialize() {
        if (initialized) {
            return;
        }

        log.info("初始化SysML v2验证器...");

        try {
            // 初始化轻量级SysML解析器
            parser.initialize();

            initialized = true;
            log.info("SysML v2验证器初始化完成");

        } catch (Exception e) {
            log.error("验证器初始化失败", e);
            errorReporter.addError("验证器初始化失败: " + e.getMessage(),
                                 0, 0, "INIT_FAILED");
            throw new RuntimeException("验证器初始化失败", e);
        }
    }

    /**
     * 验证SysML v2文件
     *
     * @param filePath SysML v2文件路径
     * @return 验证结果
     */
    public ValidationResult validateFile(String filePath) {
        long startTime = System.currentTimeMillis();

        if (!initialized) {
            initialize();
        }

        log.info("开始验证文件: {}", filePath);
        errorReporter.clear();

        Path path = Paths.get(filePath);

        // 检查文件是否存在
        if (!Files.exists(path)) {
            errorReporter.addError("文件不存在: " + filePath, 0, 0, "FILE_NOT_FOUND");
            return ValidationResult.builder()
                    .success(false)
                    .errorReporter(errorReporter)
                    .processingTimeMs(System.currentTimeMillis() - startTime)
                    .build();
        }

        // 检查文件是否可读
        if (!Files.isReadable(path)) {
            errorReporter.addError("文件无法读取: " + filePath, 0, 0, "FILE_NOT_READABLE");
            return ValidationResult.builder()
                    .success(false)
                    .errorReporter(errorReporter)
                    .processingTimeMs(System.currentTimeMillis() - startTime)
                    .build();
        }

        try {
            // 读取文件内容
            String content = Files.readString(path);
            return validateContent(content, filePath);

        } catch (IOException e) {
            log.error("读取文件失败: {}", filePath, e);
            errorReporter.addError("读取文件失败: " + e.getMessage(), 0, 0, "FILE_READ_ERROR");
            return ValidationResult.builder()
                    .success(false)
                    .errorReporter(errorReporter)
                    .processingTimeMs(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    /**
     * 验证SysML v2内容
     *
     * @param content SysML v2内容
     * @param sourceName 源名称（用于错误报告）
     * @return 验证结果
     */
    public ValidationResult validateContent(String content, String sourceName) {
        long startTime = System.currentTimeMillis();

        if (!initialized) {
            initialize();
        }

        log.debug("开始验证内容，长度: {} 字符", content.length());
        errorReporter.clear();

        try {
            // 使用轻量级SysML解析器进行解析
            LightweightSysMLParser.ParseResult parseResult = parser.parseContent(content);

            // 如果解析失败，直接返回错误结果
            if (!parseResult.isSuccess()) {
                // 将解析错误添加到错误报告器
                parseResult.getErrors().forEach(error ->
                    errorReporter.addError(error, 0, 0, "PARSE_ERROR"));

                return ValidationResult.builder()
                        .success(false)
                        .errorReporter(errorReporter)
                        .processingTimeMs(System.currentTimeMillis() - startTime)
                        .build();
            }

            // 处理未定义引用错误
            parseResult.getUndefinedReferences().forEach(ref -> {
                String message = ref.getFormattedMessage();
                errorReporter.addError(message, ref.getLineNumber(), ref.getColumnNumber(), "UNDEFINED_REFERENCE");
            });

            boolean success = !errorReporter.hasErrors();
            long processingTime = System.currentTimeMillis() - startTime;

            log.info("验证完成: {} - {} (耗时: {}ms)", sourceName, success ? "成功" : "失败", processingTime);

            return ValidationResult.builder()
                    .success(success)
                    .errorReporter(errorReporter)
                    .processingTimeMs(processingTime)
                    .build();

        } catch (Exception e) {
            log.error("验证过程中发生异常", e);
            errorReporter.addError("验证过程异常: " + e.getMessage(),
                                 0, 0, "VALIDATION_EXCEPTION");
            return ValidationResult.builder()
                    .success(false)
                    .errorReporter(errorReporter)
                    .processingTimeMs(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

  
    /**
     * 获取错误报告器
     */
    public ErrorReporter getErrorReporter() {
        return errorReporter;
    }

    /**
     * 获取轻量级SysML解析器
     */
    public LightweightSysMLParser getParser() {
        return parser;
    }

    /**
     * 检查验证器是否已初始化
     */
    public boolean isInitialized() {
        return initialized;
    }
}