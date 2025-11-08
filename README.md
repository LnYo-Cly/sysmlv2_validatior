# SysML v2 Validator

一个轻量级的SysML v2语法和语义验证工具，专为快速、准确的模型验证而设计。

## 🚀 快速开始

### 系统要求
- Java 17 或更高版本
- 最低 256MB 可用内存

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

### 📖 用户文档
| 文档 | 描述 | 适用对象 |
|------|------|----------|
| [用户指南](USER_GUIDE.md) | 完整的使用手册和功能介绍 | **所有用户** |
| [使用示例和最佳实践](EXAMPLES_AND_BEST_PRACTICES.md) | 详细示例和开发建议 | 开发者和用户 |
| [安装配置和部署指南](INSTALLATION_AND_DEPLOYMENT.md) | 安装、配置和部署说明 | 系统管理员 |

### 🔧 技术文档
| 文档 | 描述 | 适用对象 |
|------|------|----------|
| [项目总结](PROJECT_SUMMARY.md) | 技术架构和实现总结 | 技术决策者 |
| [最终项目总结](FINAL_PROJECT_SUMMARY.md) | 完整项目历程和成果展示 | 项目管理者 |
| [测试用例和覆盖](TEST_CASES_AND_COVERAGE.md) | 测试策略和质量保证 | QA工程师 |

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
