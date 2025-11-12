# SysML v2 Validator

一个基于ANTLR v4的完整SysML v2语法和语义验证工具，提供100%的SysML v2规范支持和企业级验证能力。

> 🚀 **最新版本**: 默认使用ANTLR完整解析器，支持复杂嵌套结构，完美集成Python生态系统！

## 🚀 快速开始

### 系统要求
- Java 17 或更高版本
- 最低 256MB 可用内存

### 🔥 ANTLR完整解析架构

| 解析器 | 启动时间 | 内存使用 | 语法支持 | 适用场景 |
|--------|----------|----------|----------|----------|
| **ANTLR完整版** | ~480ms* | ~100MB | **完整规范(100%)** | 生产环境、IDE集成、Python集成 |

*冷启动时间，热启动仅1-2ms

### 基本使用
```bash
# 验证SysML文件
java -jar target/sysml-v2-validator-1.0.0.jar model.sysml

# 详细输出
java -jar target/sysml-v2-validator-1.0.0.jar -v model.sysml

# 保存结果到文件
java -jar target/sysml-v2-validator-1.0.0.jar -o report.txt model.sysml
```

## 📚 文档导航

### 📖 核心文档
| 文档 | 描述 | 适用对象 |
|------|------|----------|
| **[SysML v2验证器完整文档](SysML%20v2验证器完整文档.md)** | 📖 **完整的项目文档** - 包含用户指南、技术架构、使用示例、测试策略等所有内容 | **所有用户和开发者** |
| **[Python集成指南](python_integration_guide.md)** | 🐍 **Python生态系统完整集成方案** - 包含子进程调用、热启动优化、PyJNI集成等 | **Python开发者和数据科学家** |

### 🔧 技术参考
| 文档 | 描述 | 适用对象 |
|------|------|----------|
| [MontiCore依赖问题分析](component-symbol-dependency-analysis.md) | MontiCore技术选型深度分析和决策过程 | 技术架构师 |
| [SysML v2资源导航](SYSML_RESOURCES.md) | SysML v2官方资源和学习路径 | 学习者和开发者 |

## ✨ 核心特性

- ✅ **完整语法支持**: 100% SysML v2规范，包括复杂嵌套结构
- ✅ **高性能解析**: 冷启动~480ms，热启动1-2ms
- ✅ **精确错误定位**: 字符级错误报告
- ✅ **企业级架构**: 基于ANTLR v4 + HAMR语法文件
- ✅ **Python友好**: 提供多种Python集成方案
- ✅ **跨平台兼容**: 纯Java实现，无平台依赖
- ✅ **持续维护**: 活跃开发和社区支持

## 🎯 支持的SysML语法

### 基本语法
```sysml
package PackageName;

part def PartName {
    attributeName : Type;
}

port def PortName {
    in attribute input : Real;
    out attribute output : String;
}
```

### 标准类型
- **基础类型**: Boolean, String, Real, Integer, Natural, Positive
- **数值类型**: Complex, Rational, DataValue, ScalarValue
- **系统类型**: 34个预定义类型

## 🔧 构建和运行

### 从源码构建
```bash
# 克隆项目
git clone <repository-url>
cd sysml-v2-validator

# 编译项目
mvn clean compile

# 打包JAR
mvn package -DskipTests

# 运行验证器
java -jar target/sysml-v2-validator-1.0.0.jar --version
```

### Docker运行
```bash
# 构建Docker镜像
docker build -t sysml-validator .

# 运行容器
docker run --rm -v $(pwd)/models:/data sysml-validator /data/model.sysml
```

## 📊 性能指标

| 指标 | 实际表现 | 目标 | 状态 |
|------|----------|------|------|
| **冷启动时间** | ~480ms | < 1秒 | ✅ 达标 |
| **热启动时间** | 1-2ms | < 10ms | ✅ 超额完成 |
| **内存使用** | ~100MB | < 200MB | ✅ 达标 |
| **复杂嵌套解析** | ~133ms | < 500ms | ✅ 超额完成 |
| **错误定位精度** | 字符级 | 行级 | ✅ 超额完成 |

## 🛠️ 开发状态

- **当前版本**: v1.0.0 (Production Ready)
- **开发状态**: ✅ 生产就绪，ANTLR完整集成
- **维护状态**: 🔄 持续维护和改进
- **Python集成**: ✅ 完整支持，包含热启动优化
- **许可证**: MIT License

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 🙏 致谢

感谢所有为SysML v2生态系统做出贡献的开发者和组织。

## 🔗 相关链接

### SysML v2 官方资源
- **SysML v2 Release**: [Systems-Modeling/SysML-v2-Release](https://github.com/Systems-Modeling/SysML-v2-Release)
- **SysML v2 Pilot Implementation**: [Systems-Modeling/SysML-v2-Pilot-Implementation](https://github.com/Systems-Modeling/SysML-v2-Pilot-Implementation)
- **OMG SysML v2 页面**: [https://www.omg.org/spec/SysML/](https://www.omg.org/spec/SysML/)

### 技术参考
- **KerML 语言规范**: [Systems-Modeling/KerML](https://github.com/Systems-Modeling/KerML)
- **SysML API 文档**: [SysML-v2-Pilot-Implementation API](https://systems-modeling.github.io/SysML-v2-Pilot-Implementation/)

---

*最后更新: 2025年11月12日*
