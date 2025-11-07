package com.sysmlvalidator;

import com.sysmlvalidator.error.ErrorReporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.File;
import java.util.concurrent.Callable;

/**
 * SysML v2验证器命令行接口
 * 提供用户友好的CLI工具来验证SysML v2文件
 *
 * @author SysML Validator Team
 * @version 1.0.0
 */
@Command(
        name = "sysml-validator",
        mixinStandardHelpOptions = true,
        version = "SysML v2 Validator 1.0.0",
        description = "轻量级SysML v2语法和语义验证器，支持详细的错误报告"
)
public class SysMLValidatorCLI implements Callable<Integer> {

    private static final Logger logger = LoggerFactory.getLogger(SysMLValidatorCLI.class);

    @Parameters(
            index = "0",
            description = "要验证的SysML v2文件路径",
            arity = "0..1"
    )
    private File inputFile;

    @Option(
            names = {"-v", "--verbose"},
            description = "详细输出模式，显示更多调试信息"
    )
    private boolean verbose;

    @Option(
            names = {"-q", "--quiet"},
            description = "静默模式，仅输出错误信息"
    )
    private boolean quiet;

    @Option(
            names = {"-o", "--output"},
            description = "输出报告到指定文件"
    )
    private File outputFile;

    @Option(
            names = {"--version"},
            versionHelp = true,
            description = "显示版本信息"
    )
    private boolean versionRequested;

    @Option(
            names = {"-h", "--help"},
            usageHelp = true,
            description = "显示帮助信息"
    )
    private boolean helpRequested;

    private final SysMLValidator validator;

    public SysMLValidatorCLI() {
        this.validator = new SysMLValidator();
    }

    @Override
    public Integer call() throws Exception {
        // 配置日志级别
        configureLogging();

        // 检查是否提供了输入文件
        if (inputFile == null) {
            System.err.println("错误: 必须指定要验证的SysML v2文件");
            System.err.println("使用 --help 查看使用说明");
            return 1;
        }

        try {
            // 执行验证
            long startTime = System.currentTimeMillis();
            ValidationResult result = validator.validateFile(inputFile.getAbsolutePath());
            long endTime = System.currentTimeMillis();

            // 创建包含处理时间的结果
            ValidationResult resultWithTiming = new ValidationResult(
                    result.isSuccess(),
                    result.getErrorReporter(),
                    endTime - startTime
            );

            // 输出结果
            return outputResults(resultWithTiming);

        } catch (Exception e) {
            logger.error("验证过程发生异常", e);
            if (!quiet) {
                System.err.println("验证失败: " + e.getMessage());
            }
            return 2;
        }
    }

    /**
     * 配置日志级别
     */
    private void configureLogging() {
        if (verbose) {
            System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "debug");
        } else if (quiet) {
            System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "error");
        } else {
            System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "info");
        }
    }

    /**
     * 输出验证结果
     */
    private Integer outputResults(ValidationResult result) throws Exception {
        String report = quiet ?
                result.getErrorReporter().generateReport() :
                result.getDetailedReport();

        if (outputFile != null) {
            // 输出到文件
            java.nio.file.Files.writeString(outputFile.toPath(), report);
            if (!quiet) {
                System.out.println("验证报告已写入: " + outputFile.getAbsolutePath());
            }
        } else {
            // 输出到控制台
            if (!quiet) {
                System.out.println(report);
            } else {
                // 静默模式仅输出错误
                ErrorReporter errorReporter = result.getErrorReporter();
                if (errorReporter.hasErrors()) {
                    System.out.println(errorReporter.generateReport());
                }
            }
        }

        // 返回适当的退出码
        if (result.isSuccess()) {
            if (result.hasWarnings()) {
                return 0; // 成功但有警告
            }
            return 0; // 完全成功
        } else {
            return 1; // 验证失败
        }
    }

    /**
     * 主入口方法
     */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new SysMLValidatorCLI()).execute(args);
        System.exit(exitCode);
    }
}