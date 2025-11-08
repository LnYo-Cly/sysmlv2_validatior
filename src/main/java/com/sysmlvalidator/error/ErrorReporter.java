package com.sysmlvalidator.error;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 错误报告器，负责收集、格式化和输出验证错误信息
 *
 * @author SysML Validator Team
 * @version 1.0.0
 */
public class ErrorReporter {

    private final List<ValidationException> errors;
    private final List<ValidationException> warnings;
    private final List<ValidationException> infos;

    public ErrorReporter() {
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.infos = new ArrayList<>();
    }

    /**
     * 添加错误
     */
    public void addError(ValidationException error) {
        if (error.getSeverity() == ErrorSeverity.ERROR) {
            errors.add(error);
        } else if (error.getSeverity() == ErrorSeverity.WARNING) {
            warnings.add(error);
        } else {
            infos.add(error);
        }
    }

    /**
     * 添加错误（便捷方法）
     */
    public void addError(String message, int line, int column, String errorCode) {
        addError(new ValidationException(message, line, column, errorCode, ErrorSeverity.ERROR));
    }

    /**
     * 添加警告（便捷方法）
     */
    public void addWarning(String message, int line, int column, String errorCode) {
        addError(new ValidationException(message, line, column, errorCode, ErrorSeverity.WARNING));
    }

    /**
     * 添加信息（便捷方法）
     */
    public void addInfo(String message, int line, int column, String errorCode) {
        addError(new ValidationException(message, line, column, errorCode, ErrorSeverity.INFO));
    }

    /**
     * 检查是否有错误
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * 检查是否有警告
     */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }

    /**
     * 获取总问题数
     */
    public int getTotalIssueCount() {
        return errors.size() + warnings.size() + infos.size();
    }

    /**
     * 获取错误列表
     */
    public List<ValidationException> getErrors() {
        return new ArrayList<>(errors);
    }

    /**
     * 获取警告列表
     */
    public List<ValidationException> getWarnings() {
        return new ArrayList<>(warnings);
    }

    /**
     * 获取信息列表
     */
    public List<ValidationException> getInfos() {
        return new ArrayList<>(infos);
    }

    /**
     * 获取所有问题
     */
    public List<ValidationException> getAllIssues() {
        List<ValidationException> allIssues = new ArrayList<>();
        allIssues.addAll(errors);
        allIssues.addAll(warnings);
        allIssues.addAll(infos);
        return allIssues;
    }

    /**
     * 获取错误字符串列表
     */
    public List<String> getErrorStrings() {
        return errors.stream()
                .map(ValidationException::getMessage)
                .collect(Collectors.toList());
    }

    /**
     * 获取警告字符串列表
     */
    public List<String> getWarningStrings() {
        return warnings.stream()
                .map(ValidationException::getMessage)
                .collect(Collectors.toList());
    }

    /**
     * 生成格式化的错误报告
     */
    public String generateReport() {
        StringBuilder report = new StringBuilder();

        if (hasErrors()) {
            report.append("错误发现 (").append(errors.size()).append("):\n");
            for (ValidationException error : errors) {
                report.append(error.getFormattedMessage()).append("\n");
            }
            report.append("\n");
        }

        if (hasWarnings()) {
            report.append("警告发现 (").append(warnings.size()).append("):\n");
            for (ValidationException warning : warnings) {
                report.append(warning.getFormattedMessage()).append("\n");
            }
            report.append("\n");
        }

        if (!infos.isEmpty()) {
            report.append("信息提示 (").append(infos.size()).append("):\n");
            for (ValidationException info : infos) {
                report.append(info.getFormattedMessage()).append("\n");
            }
        }

        if (!hasErrors() && !hasWarnings() && infos.isEmpty()) {
            report.append("✓ 验证通过，未发现问题\n");
        }

        return report.toString();
    }

    /**
     * 生成简洁摘要
     */
    public String generateSummary() {
        return String.format("验证完成 - 错误: %d, 警告: %d, 信息: %d",
                           errors.size(), warnings.size(), infos.size());
    }

    /**
     * 清空所有报告
     */
    public void clear() {
        errors.clear();
        warnings.clear();
        infos.clear();
    }

    @Override
    public String toString() {
        return generateReport();
    }
}