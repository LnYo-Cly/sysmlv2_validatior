package com.sysmlvalidator;

import com.sysmlvalidator.error.ErrorReporter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * 验证结果类，封装验证操作的输出结果
 * 使用Lombok简化样板代码
 *
 * @author SysML Validator Team
 * @version 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
public class ValidationResult {

    private final boolean success;
    private final ErrorReporter errorReporter;
    private final long processingTimeMs;
    private final long parseTimeMs;

    /**
     * 构造函数 - 默认处理时间为0
     */
    public ValidationResult(boolean success, ErrorReporter errorReporter) {
        this(success, errorReporter, 0, 0);
    }

    /**
     * 构造函数 - 指定处理时间，解析时间为0
     */
    public ValidationResult(boolean success, ErrorReporter errorReporter, long processingTimeMs) {
        this(success, errorReporter, processingTimeMs, 0);
    }

    /**
     * 验证是否有错误
     */
    public boolean hasErrors() {
        return errorReporter != null && errorReporter.hasErrors();
    }

    /**
     * 验证是否有警告
     */
    public boolean hasWarnings() {
        return errorReporter != null && errorReporter.hasWarnings();
    }

    /**
     * 获取总问题数
     */
    public int getTotalIssueCount() {
        return errorReporter != null ? errorReporter.getTotalIssueCount() : 0;
    }

    /**
     * 生成验证结果摘要
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder();

        if (success) {
            summary.append("✓ 验证成功");
        } else {
            summary.append("✗ 验证失败");
        }

        if (processingTimeMs > 0) {
            summary.append(" (耗时: ").append(processingTimeMs).append("ms)");
        }

        summary.append(" - ").append(errorReporter.generateSummary());

        return summary.toString();
    }

    /**
     * 生成详细的验证报告
     */
    public String getDetailedReport() {
        StringBuilder report = new StringBuilder();

        report.append("=".repeat(60)).append("\n");
        report.append("SysML v2 验证报告\n");
        report.append("=".repeat(60)).append("\n");
        report.append("验证结果: ").append(success ? "成功" : "失败").append("\n");

        if (processingTimeMs > 0) {
            report.append("处理时间: ").append(processingTimeMs).append(" 毫秒\n");
        }

        if (parseTimeMs > 0) {
            report.append("解析时间: ").append(parseTimeMs).append(" 毫秒\n");
        }

        report.append("问题统计: ").append(errorReporter.generateSummary()).append("\n");
        report.append("\n");

        if (hasErrors() || hasWarnings()) {
            report.append(errorReporter.generateReport());
        } else {
            report.append("✓ 未发现问题，文件验证通过\n");
        }

        report.append("=".repeat(60)).append("\n");

        return report.toString();
    }

    @Override
    public String toString() {
        return getSummary();
    }
}