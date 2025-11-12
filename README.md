# SysML v2 Validator

一个双重架构的SysML v2语法和语义验证工具，支持从轻量级到生产级的完整验证能力。

> 🎉 **重大更新**: 成功集成ANTLR v4 + HAMR SysML v2语法文件，实现完整的SysML v2规范支持！

## 🚀 快速开始

### 系统要求
- Java 17 或更高版本
- 最低 256MB 可用内存

### 🔥 双重解析架构

| 解析器 | 启动时间 | 内存使用 | 语法支持 | 适用场景 |
|--------|----------|----------|----------|----------|
| **轻量级正则** | ~0.5秒 | ~50MB | 基础语法 | 快速原型、日常开发 |
| **ANTLR完整版** | ~126ms* | ~100MB | 完整规范 | 生产环境、IDE集成 |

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

### 🔧 技术参考
| 文档 | 描述 | 适用对象 |
|------|------|----------|
| [MontiCore依赖问题分析](component-symbol-dependency-analysis.md) | MontiCore技术选型深度分析和决策过程 | 技术架构师 |
| [SysML v2资源导航](SYSML_RESOURCES.md) | SysML v2官方资源和学习路径 | 学习者和开发者 |

## ✨ 核心特性

- ✅ **快速启动**: 启动时间 < 1秒
- ✅ **轻量级**: 内存占用 < 100MB
- ✅ **智能验证**: 语法检查 + 语义验证 + 拼写建议
- ✅ **精确定位**: 提供准确的行号和列号错误信息
- ✅ **系统库支持**: 内置34个标准SysML类型
- ✅ **命令行友好**: 完整的CLI界面和多种运行模式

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
| **启动时间** | ~0.5秒 | < 2秒 | ✅ 超额完成 |
| **内存使用** | ~50MB | < 100MB | ✅ 超额完成 |
| **小文件解析** | 2-5ms | < 1秒 | ✅ 超额完成 |
| **中等文件解析** | 10-20ms | < 5秒 | ✅ 超额完成 |

## 🛠️ 开发状态

- **当前版本**: v1.0.0 (MVP)
- **开发状态**: ✅ MVP完成，可投入使用
- **维护状态**: 🔄 持续维护和改进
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

*最后更新: 2025年11月8日*
