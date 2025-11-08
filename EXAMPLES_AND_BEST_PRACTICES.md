# SysML v2 Validator 使用示例和最佳实践

## 目录

1. [基础使用示例](#基础使用示例)
2. [高级使用场景](#高级使用场景)
3. [错误处理示例](#错误处理示例)
4. [性能优化实践](#性能优化实践)
5. [集成最佳实践](#集成最佳实践)
6. [常见问题解决](#常见问题解决)
7. [开发工作流集成](#开发工作流集成)

## 基础使用示例

### 示例1: 简单车辆模型验证

#### 创建模型文件 (vehicle_model.sysml)

```sysml
package Transportation;

part def Vehicle {
    attribute weight : Real;
    attribute maxSpeed : Real;
    attribute passengerCapacity : Integer;
}

part def Car : Vehicle {
    attribute fuelType : String;
    attribute numberOfDoors : Integer;
}

part def ElectricCar : Car {
    attribute batteryCapacity : Real;
    attribute range : Real;
}

part def Bicycle : Vehicle {
    attribute gearCount : Integer;
    attribute frameMaterial : String;
}
```

#### 验证和输出

```bash
# 基本验证
java -jar sysml-v2-validator-1.0.0.jar vehicle_model.sysml

# 详细输出
java -jar sysml-v2-validator-1.0.0.jar -v vehicle_model.sysml

# 保存报告
java -jar sysml-v2-validator-1.0.0.jar -o vehicle_validation.txt vehicle_model.sysml
```

#### 预期输出

```
=== SysML v2 验证器 v1.0.0 ===
验证文件: vehicle_model.sysml
🕐 启动时间: 0.3秒
📚 系统库: 34个类型已加载
⚡ 解析时间: 4ms

✅ 验证通过
   - 包声明: Transportation
   - Part定义: 4个 (Vehicle, Car, ElectricCar, Bicycle)
   - 属性定义: 11个
   - 继承关系: 2个 (Car继承Vehicle, ElectricCar继承Car)
   - 类型引用: 全部有效

🎉 模型语法正确，所有类型引用有效！
```

### 示例2: 包含端口和连接的系统模型

#### 创建系统模型 (control_system.sysml)

```sysml
package ControlSystem;

part def Sensor {
    attribute sensorID : Integer;
    attribute readingValue : Real;
    attribute unit : String;
    port dataOut;
}

part def Actuator {
    attribute actuatorID : Integer;
    attribute currentState : Boolean;
    port dataIn;
    port controlOut;
}

part def Controller {
    attribute controllerID : Integer;
    attribute algorithmType : String;
    port sensorInput;
    port actuatorOutput;
}

part def TemperatureControlSystem {
    part temperatureSensor : Sensor {
        attribute sensorID = 1;
        attribute readingValue : 25.5;
        attribute unit = "Celsius";
    }

    part humiditySensor : Sensor {
        attribute sensorID = 2;
        attribute readingValue = 60.0;
        attribute unit = "Percent";
    }

    part mainController : Controller {
        attribute controllerID = 1;
        attribute algorithmType = "PID";
    }

    part coolingUnit : Actuator {
        attribute actuatorID = 1;
        attribute currentState = false;
    }

    part heatingUnit : Actuator {
        attribute actuatorID = 2;
        attribute currentState = false;
    }

    // 连接定义
    connection tempSensorConnection
        connect temperatureSensor.dataOut to mainController.sensorInput;

    connection humiditySensorConnection
        connect humiditySensor.dataOut to mainController.sensorInput;

    connection coolingControlConnection
        connect mainController.actuatorOutput to coolingUnit.dataIn;

    connection heatingControlConnection
        connect mainController.actuatorOutput to heatingUnit.dataIn;
}
```

#### 验证命令

```bash
java -jar sysml-v2-validator-1.0.0.jar -v control_system.sysml -o control_system_report.txt
```

#### 预期输出

```
=== SysML v2 验证器 v1.0.0 ===
验证文件: control_system.sysml
🕐 启动时间: 0.4秒
📚 系统库: 34个类型已加载
⚡ 解析时间: 8ms

✅ 验证通过
   - 包声明: ControlSystem
   - Part定义: 4个 (Sensor, Actuator, Controller, TemperatureControlSystem)
   - 属性定义: 19个
   - 端口定义: 4个
   - 连接定义: 4个
   - 嵌套part: 5个
   - 类型引用: 全部有效

📊 系统统计:
   - 传感器数量: 2个
   - 执行器数量: 2个
   - 控制器数量: 1个
   - 连接数量: 4个

🎉 控制系统模型验证成功！结构完整，连接关系正确。
```

## 高级使用场景

### 示例3: 大型分层系统模型

#### 创建分层系统 (aerospace_system.sysml)

```sysml
package AerospaceSystem;

// 基础组件定义
part def AvionicsSystem {
    attribute systemID : Integer;
    attribute softwareVersion : String;
    attribute operationalStatus : Boolean;
}

part def NavigationSystem : AvionicsSystem {
    attribute gpsAccuracy : Real;
    attribute waypointCount : Integer;
    port navigationData;
}

part def CommunicationSystem : AvionicsSystem {
    attribute frequency : Real;
    attribute channelCount : Integer;
    port communicationLink;
}

part def PowerSystem {
    attribute voltage : Real;
    attribute current : Real;
    attribute batteryCapacity : Real;
    port powerOutput;
}

// 载具定义
part def Aircraft {
    attribute aircraftID : String;
    attribute maxAltitude : Real;
    attribute cruiseSpeed : Real;
    attribute range : Real;

    part navSystem : NavigationSystem;
    part commSystem : CommunicationSystem;
    part powerSystem : PowerSystem;

    // 系统间连接
    connection navPowerConnection
        connect powerSystem.powerOutput to navSystem.powerInput;

    connection commPowerConnection
        connect powerSystem.powerOutput to commSystem.powerInput;

    connection navCommConnection
        connect navSystem.navigationData to commSystem.communicationLink;
}

part def Satellite : Aircraft {
    attribute orbitalAltitude : Real;
    attribute inclination : Real;
    attribute groundStationCount : Integer;

    part groundStation : CommunicationSystem;

    connection satGroundConnection
        connect commSystem.communicationLink to groundStation.communicationLink;
}

part def Drone : Aircraft {
    attribute flightTime : Real;
    attribute payloadCapacity : Real;
    attribute cameraResolution : Real;

    part cameraSystem : NavigationSystem;
    part telemetrySystem : CommunicationSystem;
}
```

#### 验证大型模型

```bash
# 使用详细模式验证
java -jar sysml-v2-validator-1.0.0.jar -v aerospace_system.sysml

# 为大型文件增加内存
java -Xmx512m -jar sysml-v2-validator-1.0.0.jar aerospace_system.sysml
```

### 示例4: 批量验证工作流

#### 创建验证脚本 (validate_project.sh)

```bash
#!/bin/bash

# SysML v2 项目批量验证脚本
# 使用方法: ./validate_project.sh [项目目录]

PROJECT_DIR=${1:-"models"}
VALIDATOR_JAR="sysml-v2-validator-1.0.0.jar"
REPORT_DIR="validation_reports"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")

echo "=== SysML v2 项目验证 ==="
echo "时间: $(date)"
echo "项目目录: $PROJECT_DIR"
echo "报告目录: $REPORT_DIR"
echo ""

# 创建报告目录
mkdir -p "$REPORT_DIR"

# 初始化统计变量
total_files=0
passed_files=0
failed_files=0
total_errors=0
total_warnings=0

# 查找所有.sysml文件
echo "🔍 扫描SysML文件..."
sysml_files=($(find "$PROJECT_DIR" -name "*.sysml" -type f))
total_files=${#sysml_files[@]}

if [ $total_files -eq 0 ]; then
    echo "❌ 未找到.sysml文件"
    exit 1
fi

echo "📁 找到 $total_files 个SysML文件"
echo ""

# 验证每个文件
for file in "${sysml_files[@]}"; do
    echo "🔍 验证: $(basename "$file")"

    # 运行验证器
    if java -jar "$VALIDATOR_JAR" -q "$file" > /dev/null 2>&1; then
        echo "   ✅ 通过"
        ((passed_files++))

        # 生成详细报告
        report_file="$REPORT_DIR/$(basename "$file" .sysml)_$TIMESTAMP.txt"
        java -jar "$VALIDATOR_JAR" -v "$file" > "$report_file"
    else
        echo "   ❌ 失败"
        ((failed_files++))

        # 生成错误报告
        error_file="$REPORT_DIR/$(basename "$file" .sysml)_errors_$TIMESTAMP.txt"
        java -jar "$VALIDATOR_JAR" "$file" > "$error_file"

        # 统计错误数量
        errors=$(java -jar "$VALIDATOR_JAR" "$file" 2>&1 | grep -c "❌" || echo "0")
        warnings=$(java -jar "$VALIDATOR_JAR" "$file" 2>&1 | grep -c "⚠️" || echo "0")
        total_errors=$((total_errors + errors))
        total_warnings=$((total_warnings + warnings))

        echo "      错误: $errors, 警告: $warnings"
    fi
done

# 生成汇总报告
summary_file="$REPORT_DIR/validation_summary_$TIMESTAMP.txt"
cat > "$summary_file" << EOF
=== SysML v2 项目验证汇总报告 ===
时间: $(date)
项目目录: $PROJECT_DIR

📊 统计信息:
   总文件数: $total_files
   通过文件: $passed_files
   失败文件: $failed_files
   总错误数: $total_errors
   总警告数: $total_warnings

📈 成功率: $(( passed_files * 100 / total_files ))%

详细报告文件:
$(find "$REPORT_DIR" -name "*_$TIMESTAMP.txt" -exec basename {} \;)

EOF

echo ""
echo "=== 验证完成 ==="
echo "📊 汇总统计:"
echo "   总文件数: $total_files"
echo "   通过文件: $passed_files"
echo "   失败文件: $failed_files"
echo "   总错误数: $total_errors"
echo "   总警告数: $total_warnings"
echo "   成功率: $(( passed_files * 100 / total_files ))%"
echo ""
echo "📁 报告目录: $REPORT_DIR"
echo "📄 汇总报告: $summary_file"

# 返回适当的退出码
if [ $failed_files -eq 0 ]; then
    echo "🎉 所有文件验证通过！"
    exit 0
else
    echo "⚠️  有 $failed_files 个文件需要修复"
    exit 1
fi
```

#### 使用脚本验证项目

```bash
# 给脚本执行权限
chmod +x validate_project.sh

# 验证当前目录的models文件夹
./validate_project.sh

# 验证指定目录
./validate_project.sh /path/to/project/models

# 验证结果将保存在validation_reports目录中
```

## 错误处理示例

### 示例5: 常见错误类型和修复

#### 错误类型1: 拼写错误

**错误代码** (spelling_errors.sysml):

```sysml
package ErrorExamples;

part def Vehcle {                    // 拼写错误: Vehicle
    attribute mas : Real;             // 拼写错误: mass
    attribute enginSize : Real;       // 拼写错误: engineSize
    attribute maxSpeed : Real;        // 正确
}

part def Car : Vehcle {
    attribute dorCount : Integer;     // 拼写错误: doorCount
    attribute colorr : String;        // 拼写错误: color
    attribute fuelType : Strng;       // 拼写错误: String
}
```

**验证命令和输出**:

```bash
java -jar sysml-v2-validator-1.0.0.jar spelling_errors.sysml
```

**输出结果**:

```
❌ 验证失败 - 发现问题

🚨 错误 (6个):
   1. 未定义的类型 'Vehcle' 在第2行第10列, 建议使用: Vehicle
   2. 未定义的类型 'mas' 在第3行第17列, 建议使用: mass
   3. 未定义的类型 'enginSize' 在第4行第17列, 建议使用: engineSize
   4. 未定义的类型 'dorCount' 在第8行第17列, 建议使用: doorCount
   5. 未定义的类型 'colorr' 在第9行第17列, 建议使用: color
   6. 未定义的类型 'Strng' 在第10行第17列, 建议使用: String

💡 修复建议:
   - 第2行: 将 'Vehcle' 改为 'Vehicle'
   - 第3行: 将 'mas' 改为 'mass'
   - 第4行: 将 'enginSize' 改为 'engineSize'
   - 第8行: 将 'dorCount' 改为 'doorCount'
   - 第9行: 将 'colorr' 改为 'color'
   - 第10行: 将 'Strng' 改为 'String'

📊 总结: 6个错误, 0个警告
```

#### 错误类型2: 语法结构错误

**错误代码** (syntax_errors.sysml):

```sysml
package ErrorExamples;

part def TestPart {
    attribute value1 : Real;
    attribute value2 : String;
// 缺少闭合大括号

part def AnotherPart {
    attribute number : Integer;
    attribute flag : Boolean;
}
// 多余的闭合大括号
}
```

**验证命令和输出**:

```bash
java -jar sysml-v2-validator-1.0.0.jar syntax_errors.sysml
```

**输出结果**:

```
❌ 验证失败 - 发现问题

🚨 错误 (2个):
   1. 大括号不平衡: 缺少 1 个 '}' 在第7行第0列
   2. 大括号不平衡: 多出 1 个 '}' 在第12行第0列

💡 修复建议:
   - 在第7行前添加缺失的闭合大括号 '}'
   - 删除第12行多余的闭合大括号 '}'

📊 总结: 2个错误, 0个警告
```

#### 错误类型3: 混合错误

**错误代码** (mixed_errors.sysml):

```sysml
package MixedErrors;

part def Computr {                  // 拼写错误
    attribute procesor : String;     // 拼写错误
    attribute ramSize : Integer;
    attribute storage : Real;
    // 缺少闭合大括号

part def Monitor {
    attribute screenSize : Real;
    attribute resolution : Strng;   // 拼写错误
    attribute colorDepth : Integer;
}

part def Keybard {                  // 拼写错误
    attribute keyCount : Integer;
    attribute layout : String;
}
// 多余的大括号
}
```

**验证和修复步骤**:

```bash
# 步骤1: 基本检查
java -jar sysml-v2-validator-1.0.0.jar mixed_errors.sysml

# 步骤2: 详细分析
java -jar sysml-v2-validator-1.0.0.jar -v mixed_errors.sysml > error_report.txt

# 步骤3: 根据报告修复错误
cat error_report.txt
```

## 性能优化实践

### 示例6: 大文件处理优化

#### 创建大型模型 (large_system.sysml)

```sysml
package LargeSystem;

// 大型系统包含许多组件
part def ComplexComponent {
    attribute id : Integer;
    attribute name : String;
    attribute status : Boolean;
    attribute value : Real;
    attribute timestamp : String;
    port dataPort;
}

part def LargeSystem {
    // 包含大量子组件
    part component1 : ComplexComponent;
    part component2 : ComplexComponent;
    part component3 : ComplexComponent;
    part component4 : ComplexComponent;
    part component5 : ComplexComponent;
    part component6 : ComplexComponent;
    part component7 : ComplexComponent;
    part component8 : ComplexComponent;
    part component9 : ComplexComponent;
    part component10 : ComplexComponent;

    // 大量连接定义
    connection conn1
        connect component1.dataPort to component2.dataPort;
    connection conn2
        connect component2.dataPort to component3.dataPort;
    connection conn3
        connect component3.dataPort to component4.dataPort;
    connection conn4
        connect component4.dataPort to component5.dataPort;
    connection conn5
        connect component5.dataPort to component6.dataPort;
    connection conn6
        connect component6.dataPort to component7.dataPort;
    connection conn7
        connect component7.dataPort to component8.dataPort;
    connection conn8
        connect component8.dataPort to component9.dataPort;
    connection conn9
        connect component9.dataPort to component10.dataPort;
}
```

#### 性能优化验证命令

```bash
# 标准验证
time java -jar sysml-v2-validator-1.0.0.jar large_system.sysml

# 静默模式验证（更快）
time java -jar sysml-v2-validator-1.0.0.jar -q large_system.sysml

# 增加内存限制
java -Xmx1g -jar sysml-v2-validator-1.0.0.jar large_system.sysml

# 并行验证多个大文件
for file in large_*.sysml; do
    java -jar sysml-v2-validator-1.0.0.jar -q "$file" &
done
wait
```

### 示例7: 批量处理优化脚本

#### 创建高性能批量验证脚本 (fast_validate.sh)

```bash
#!/bin/bash

# 高性能批量验证脚本
# 使用并行处理和优化参数

VALIDATOR_JAR="sysml-v2-validator-1.0.0.jar"
PROJECT_DIR=${1:-"models"}
MAX_PARALLEL=${2:-4}  # 最大并行进程数

echo "🚀 高性能批量验证开始..."
echo "项目目录: $PROJECT_DIR"
echo "并行进程: $MAX_PARALLEL"
echo ""

# 查找所有SysML文件
mapfile -t sysml_files < <(find "$PROJECT_DIR" -name "*.sysml" -type f)
total_files=${#sysml_files[@]}

if [ $total_files -eq 0 ]; then
    echo "❌ 未找到.sysml文件"
    exit 1
fi

echo "📁 找到 $total_files 个文件，开始验证..."
echo ""

# 初始化统计
declare -a pids=()
declare -a file_names=()
processed=0
passed=0
failed=0

# 并行处理函数
validate_file() {
    local file="$1"
    local start_time=$(date +%s.%N)

    if java -Xmx256m -jar "$VALIDATOR_JAR" -q "$file" 2>/dev/null; then
        local end_time=$(date +%s.%N)
        local duration=$(echo "$end_time - $start_time" | bc -l)
        echo "✅ $(basename "$file") (${duration}s)"
        return 0
    else
        local end_time=$(date +%s.%N)
        local duration=$(echo "$end_time - $start_time" | bc -l)
        echo "❌ $(basename "$file") (${duration}s)"
        return 1
    fi
}

# 并行验证文件
for file in "${sysml_files[@]}"; do
    # 控制并发进程数
    while [ ${#pids[@]} -ge $MAX_PARALLEL ]; do
        for i in "${!pids[@]}"; do
            if ! kill -0 "${pids[i]}" 2>/dev/null; then
                wait "${pids[i]}"
                if [ $? -eq 0 ]; then
                    ((passed++))
                else
                    ((failed++))
                fi
                unset pids[i]
                unset file_names[i]
                break
            fi
        done
        sleep 0.1
    done

    # 启动新的验证进程
    validate_file "$file" &
    pids+=($!)
    file_names+=("$(basename "$file")")
    ((processed++))

    # 显示进度
    echo -ne "进度: $processed/$total_files ($(( processed * 100 / total_files ))%)\r"
done

# 等待所有进程完成
for pid in "${pids[@]}"; do
    wait "$pid"
    if [ $? -eq 0 ]; then
        ((passed++))
    else
        ((failed++))
    fi
done

echo ""
echo ""
echo "=== 验证完成 ==="
echo "📊 汇总结果:"
echo "   处理文件: $processed"
echo "   通过文件: $passed"
echo "   失败文件: $failed"
echo "   成功率: $(( passed * 100 / processed ))%"
echo ""

if [ $failed -eq 0 ]; then
    echo "🎉 所有文件验证通过！"
    exit 0
else
    echo "⚠️  有 $failed 个文件需要修复"
    exit 1
fi
```

#### 使用高性能脚本

```bash
# 给脚本执行权限
chmod +x fast_validate.sh

# 使用4个并行进程验证
./fast_validate.sh models 4

# 使用8个并行进程验证大型项目
./fast_validate.sh large_project 8
```

## 集成最佳实践

### 示例8: Git Hook集成

#### 安装pre-commit Hook

```bash
#!/bin/bash
# .git/hooks/pre-commit

echo "🔍 SysML v2 预提交验证..."

VALIDATOR_JAR="sysml-v2-validator-1.0.0.jar"
FAILED_FILES=()

# 查找暂存的SysML文件
sysml_files=$(git diff --cached --name-only --diff-filter=ACM | grep '\.sysml$')

if [ -n "$sysml_files" ]; then
    echo "发现SysML文件变更，进行验证..."
    echo ""

    for file in $sysml_files; do
        if [ -f "$file" ]; then
            echo "验证: $file"

            if java -jar "$VALIDATOR_JAR" -q "$file" 2>/dev/null; then
                echo "   ✅ 通过"
            else
                echo "   ❌ 失败"
                FAILED_FILES+=("$file")

                # 显示简要错误信息
                echo "   错误详情:"
                java -jar "$VALIDATOR_JAR" "$file" 2>&1 | head -10 | sed 's/^/      /'
            fi

            echo ""
        fi
    done

    if [ ${#FAILED_FILES[@]} -gt 0 ]; then
        echo "❌ 提交被阻止"
        echo "以下文件验证失败:"
        for file in "${FAILED_FILES[@]}"; do
            echo "   - $file"
        done
        echo ""
        echo "请修复错误后重新提交。"
        echo "运行以下命令查看详细错误信息:"
        for file in "${FAILED_FILES[@]}"; do
            echo "   java -jar $VALIDATOR_JAR $file"
        done
        exit 1
    else
        echo "✅ 所有SysML文件验证通过"
    fi
fi

echo "🚀 预提交检查完成"
exit 0
```

#### 使用Git Hook

```bash
# 安装hook（在项目根目录执行）
cp pre-commit .git/hooks/
chmod +x .git/hooks/pre-commit

# 测试hook
git add models/*.sysml
git commit -m "测试提交"
```

### 示例9: CI/CD流水线集成

#### GitHub Actions工作流 (.github/workflows/sysml-validation.yml)

```yaml
name: SysML v2 Validation

on:
  push:
    branches: [ main, develop ]
    paths: [ '**.sysml' ]
  pull_request:
    branches: [ main ]
    paths: [ '**.sysml' ]

jobs:
  validate-sysml:
    runs-on: ubuntu-latest

    strategy:
      matrix:
        java-version: [17, 21]

    steps:
    - name: 检出代码
      uses: actions/checkout@v4

    - name: 设置Java ${{ matrix.java-version }}
      uses: actions/setup-java@v4
      with:
        java-version: ${{ matrix.java-version }}
        distribution: 'temurin'

    - name: 缓存Maven依赖
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
        restore-keys: ${{ runner.os }}-m2

    - name: 编译验证器
      run: |
        cd sysml-v2-validator
        mvn clean compile -q

    - name: 打包验证器
      run: |
        cd sysml-v2-validator
        mvn package -DskipTests -q

    - name: 查找SysML文件
      id: find-files
      run: |
        files=$(find . -name "*.sysml" -type f | tr '\n' ' ')
        echo "files=$files" >> $GITHUB_OUTPUT

    - name: 验证SysML文件
      if: steps.find-files.outputs.files != ''
      run: |
        echo "开始验证SysML文件..."
        validator_jar="sysml-v2-validator/target/sysml-v2-validator-1.0.0.jar"

        # 创建验证报告目录
        mkdir -p sysml-reports

        # 验证每个文件
        failed_count=0
        total_count=0

        for file in ${{ steps.find-files.outputs.files }}; do
          echo "验证: $file"
          ((total_count++))

          if java -jar "$validator_jar" -q "$file"; then
            echo "✅ 通过"
          else
            echo "❌ 失败"
            ((failed_count++))

            # 生成详细报告
            report_name="sysml-reports/$(basename "$file" .sysml)_report.txt"
            java -jar "$validator_jar" -v "$file" > "$report_name"
          fi
        done

        echo "验证完成: $total_count 个文件, $failed_count 个失败"

        if [ $failed_count -gt 0 ]; then
          echo "::error::有 $failed_count 个SysML文件验证失败"
          exit 1
        fi

    - name: 上传验证报告
      if: failure()
      uses: actions/upload-artifact@v3
      with:
        name: sysml-validation-reports
        path: sysml-reports/
        retention-days: 7

    - name: 评估报告摘要
      if: always()
      run: |
        echo "## SysML v2 验证报告" >> $GITHUB_STEP_SUMMARY
        echo "- Java版本: ${{ matrix.java-version }}" >> $GITHUB_STEP_SUMMARY
        echo "- 验证状态: ${{ job.status }}" >> $GITHUB_STEP_SUMMARY

        if [ -d "sysml-reports" ]; then
          report_count=$(find sysml-reports -name "*.txt" | wc -l)
          echo "- 错误报告数: $report_count" >> $GITHUB_STEP_SUMMARY
        fi
```

#### Jenkins Pipeline脚本 (Jenkinsfile)

```groovy
pipeline {
    agent any

    environment {
        JAVA_HOME = tool 'JDK 17'
        MAVEN_HOME = tool 'Maven 3.9'
        VALIDATOR_JAR = 'sysml-v2-validator/target/sysml-v2-validator-1.0.0.jar'
    }

    stages {
        stage('检出代码') {
            steps {
                checkout scm
            }
        }

        stage('编译验证器') {
            steps {
                dir('sysml-v2-validator') {
                    sh 'mvn clean compile -q'
                }
            }
        }

        stage('打包验证器') {
            steps {
                dir('sysml-v2-validator') {
                    sh 'mvn package -DskipTests -q'
                }
            }
        }

        stage('验证SysML文件') {
            steps {
                script {
                    // 查找所有SysML文件
                    def sysmlFiles = sh(
                        script: 'find . -name "*.sysml" -type f',
                        returnStdout: true
                    ).trim().split('\n')

                    if (sysmlFiles && sysmlFiles[0]) {
                        echo "发现 ${sysmlFiles.size()} 个SysML文件，开始验证..."

                        def failedFiles = []

                        sysmlFiles.each { file ->
                            echo "验证: ${file}"

                            def result = sh(
                                script: "java -jar ${env.VALIDATOR_JAR} -q '${file}'",
                                returnStatus: true
                            )

                            if (result == 0) {
                                echo "✅ 通过"
                            } else {
                                echo "❌ 失败"
                                failedFiles.add(file)

                                // 生成详细报告
                                def reportName = "sysml-reports/${file.tokenize('/')[-1].split('\\.')[0]}_report.txt"
                                sh "mkdir -p sysml-reports"
                                sh "java -jar ${env.VALIDATOR_JAR} -v '${file}' > '${reportName}'"
                            }
                        }

                        echo "验证完成: ${sysmlFiles.size()} 个文件, ${failedFiles.size()} 个失败"

                        if (failedFiles) {
                            error "以下SysML文件验证失败:\n${failedFiles.join('\n')}"
                        }
                    } else {
                        echo "未找到SysML文件"
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'sysml-reports/*.txt', allowEmptyArchive: true
        }

        success {
            echo '✅ SysML验证成功'
        }

        failure {
            echo '❌ SysML验证失败'
        }
    }
}
```

## 常见问题解决

### 示例10: 诊断和调试

#### 创建诊断脚本 (diagnose_validator.sh)

```bash
#!/bin/bash

# SysML v2 验证器诊断脚本
# 帮助诊断常见的使用问题

VALIDATOR_JAR="sysml-v2-validator-1.0.0.jar"
TEST_FILE="test_model.sysml"

echo "=== SysML v2 验证器诊断 ==="
echo ""

# 1. 检查Java环境
echo "1. 检查Java环境..."
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | head -n 1)
    echo "   ✅ Java已安装: $java_version"

    # 检查Java版本
    major_version=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$major_version" -ge 17 ]; then
        echo "   ✅ Java版本符合要求 (>= 17)"
    else
        echo "   ❌ Java版本过低，需要Java 17或更高版本"
        echo "   建议: 升级Java版本"
    fi
else
    echo "   ❌ Java未安装"
    echo "   建议: 安装Java 17或更高版本"
    exit 1
fi

# 2. 检查验证器文件
echo ""
echo "2. 检查验证器文件..."
if [ -f "$VALIDATOR_JAR" ]; then
    echo "   ✅ 验证器文件存在: $VALIDATOR_JAR"

    # 检查文件大小
    file_size=$(stat -f%z "$VALIDATOR_JAR" 2>/dev/null || stat -c%s "$VALIDATOR_JAR" 2>/dev/null)
    if [ "$file_size" -gt 1000000 ]; then  # 大于1MB
        echo "   ✅ 文件大小正常: $(( file_size / 1024 ))KB"
    else
        echo "   ⚠️  文件大小异常: $file_size 字节"
        echo "   建议: 重新下载验证器JAR文件"
    fi
else
    echo "   ❌ 验证器文件不存在: $VALIDATOR_JAR"
    echo "   建议: 检查文件路径或重新构建项目"
    exit 1
fi

# 3. 测试验证器基本功能
echo ""
echo "3. 测试验证器基本功能..."

# 创建测试文件
cat > "$TEST_FILE" << 'EOF'
package TestPackage;

part def TestPart {
    attribute value : Real;
    attribute name : String;
}
EOF

echo "   创建测试文件: $TEST_FILE"

# 测试版本命令
echo "   测试版本命令..."
if java -jar "$VALIDATOR_JAR" --version > /dev/null 2>&1; then
    version=$(java -jar "$VALIDATOR_JAR" --version 2>/dev/null)
    echo "   ✅ 版本命令正常: $version"
else
    echo "   ❌ 版本命令失败"
    echo "   建议: 检查JAR文件完整性"
fi

# 测试帮助命令
echo "   测试帮助命令..."
if java -jar "$VALIDATOR_JAR" --help > /dev/null 2>&1; then
    echo "   ✅ 帮助命令正常"
else
    echo "   ❌ 帮助命令失败"
fi

# 测试基本验证功能
echo "   测试基本验证功能..."
if java -jar "$VALIDATOR_JAR" -q "$TEST_FILE" > /dev/null 2>&1; then
    echo "   ✅ 基本验证功能正常"
else
    echo "   ❌ 基本验证功能失败"
    echo "   详细错误信息:"
    java -jar "$VALIDATOR_JAR" "$TEST_FILE" 2>&1 | head -10 | sed 's/^/      /'
fi

# 4. 检查系统资源
echo ""
echo "4. 检查系统资源..."

# 内存检查
total_memory=$(free -h 2>/dev/null | awk '/^Mem:/ {print $2}' || echo "未知")
available_memory=$(free -h 2>/dev/null | awk '/^Mem:/ {print $7}' || echo "未知")
echo "   系统内存: $total_memory"
echo "   可用内存: $available_memory"

# 磁盘空间检查
disk_space=$(df -h . 2>/dev/null | tail -1 | awk '{print $4}' || echo "未知")
echo "   可用磁盘空间: $disk_space"

# 5. 性能测试
echo ""
echo "5. 性能测试..."
echo "   测试验证器启动性能..."

start_time=$(date +%s.%N)
java -jar "$VALIDATOR_JAR" --version > /dev/null 2>&1
end_time=$(date +%s.%N)
startup_time=$(echo "$end_time - $start_time" | bc -l 2>/dev/null || echo "测量失败")

echo "   启动时间: ${startup_time}秒"

if command -v bc &> /dev/null; then
    if (( $(echo "$startup_time < 2.0" | bc -l) )); then
        echo "   ✅ 启动性能良好"
    else
        echo "   ⚠️  启动较慢，可能影响大文件处理"
    fi
fi

# 6. 清理测试文件
echo ""
echo "6. 清理..."
rm -f "$TEST_FILE"
echo "   清理完成"

# 7. 总结
echo ""
echo "=== 诊断总结 ==="
echo "如果所有检查都通过，验证器应该可以正常使用。"
echo "如果发现问题，请根据建议进行修复。"
echo ""
echo "如需进一步帮助，请查看:"
echo "- 用户指南: USER_GUIDE.md"
echo "- 项目文档: PROJECT_SUMMARY.md"
echo "- 错误日志: 运行验证器时的详细输出"
```

#### 使用诊断脚本

```bash
# 给脚本执行权限
chmod +x diagnose_validator.sh

# 运行诊断
./diagnose_validator.sh

# 保存诊断报告
./diagnose_validator.sh > validator_diagnosis.txt 2>&1
```

## 开发工作流集成

### 示例11: 完整的开发工作流

#### 项目目录结构建议

```
my_sysml_project/
├── models/                    # SysML模型文件
│   ├── requirements/
│   ├── architecture/
│   ├── detailed_design/
│   └── tests/
├── scripts/                   # 验证和构建脚本
│   ├── validate_all.sh
│   ├── validate_models.sh
│   ├── generate_reports.sh
│   └── diagnose_validator.sh
├── docs/                      # 项目文档
│   ├── model_documentation/
│   └── validation_reports/
├── tools/                     # 工具和配置
│   ├── sysml-v2-validator-1.0.0.jar
│   └── validation_config.json
├── .github/workflows/         # CI/CD配置
├── Jenkinsfile               # Jenkins配置
└── README.md                 # 项目说明
```

#### 集成验证的Makefile

```makefile
# Makefile for SysML v2 Project
# 提供统一的验证和构建命令

# 配置
VALIDATOR_JAR = tools/sysml-v2-validator-1.0.0.jar
JAVA_OPTS = -Xmx512m
SRC_DIR = models
REPORT_DIR = docs/validation_reports
SCRIPTS_DIR = scripts

# 默认目标
.PHONY: help
help:
	@echo "SysML v2 项目管理命令:"
	@echo ""
	@echo "验证命令:"
	@echo "  make validate          - 验证所有模型文件"
	@echo "  make validate-quiet    - 静默验证"
	@echo "  make validate-verbose  - 详细验证"
	@echo "  make validate-reports  - 生成验证报告"
	@echo ""
	@echo "质量检查:"
	@echo "  make check-syntax      - 检查语法错误"
	@echo "  make check-types       - 检查类型引用"
	@echo "  make check-all         - 完整质量检查"
	@echo ""
	@echo "报告生成:"
	@echo "  make reports           - 生成所有报告"
	@echo "  make clean-reports     - 清理报告文件"
	@echo ""
	@echo "工具维护:"
	@echo "  make setup             - 初始化开发环境"
	@echo "  make update-validator  - 更新验证器"
	@echo "  make diagnose          - 诊断工具状态"

# 验证命令
.PHONY: validate
validate:
	@echo "验证所有SysML模型文件..."
	@$(SCRIPTS_DIR)/validate_all.sh $(SRC_DIR)

.PHONY: validate-quiet
validate-quiet:
	@echo "静默验证模型文件..."
	@find $(SRC_DIR) -name "*.sysml" -exec java $(JAVA_OPTS) -jar $(VALIDATOR_JAR) -q {} \; -print

.PHONY: validate-verbose
validate-verbose:
	@echo "详细验证模型文件..."
	@find $(SRC_DIR) -name "*.sysml" -exec java $(JAVA_OPTS) -jar $(VALIDATOR_JAR) -v {} \;

.PHONY: validate-reports
validate-reports:
	@echo "生成验证报告..."
	@mkdir -p $(REPORT_DIR)
	@find $(SRC_DIR) -name "*.sysml" -exec sh -c 'file="{}"; java $(JAVA_OPTS) -jar $(VALIDATOR_JAR) -v "$$file" > "$(REPORT_DIR)/$$(basename $$file .sysml)_report.txt"' \;

# 质量检查
.PHONY: check-syntax
check-syntax:
	@echo "检查语法错误..."
	@find $(SRC_DIR) -name "*.sysml" -exec java $(JAVA_OPTS) -jar $(VALIDATOR_JAR) -q {} \; -exec echo "✅ {}" \;

.PHONY: check-types
check-types:
	@echo "检查类型引用..."
	@find $(SRC_DIR) -name "*.sysml" -exec sh -c 'file="{}"; echo "检查: $$file"; java $(JAVA_OPTS) -jar $(VALIDATOR_JAR) "$$file"' \;

.PHONY: check-all
check-all: validate-verbose
	@echo "完整质量检查完成"

# 报告管理
.PHONY: reports
reports: validate-reports
	@echo "生成汇总报告..."
	@$(SCRIPTS_DIR)/generate_reports.sh $(SRC_DIR) $(REPORT_DIR)

.PHONY: clean-reports
clean-reports:
	@echo "清理验证报告..."
	@rm -rf $(REPORT_DIR)/*
	@echo "报告清理完成"

# 工具维护
.PHONY: setup
setup:
	@echo "初始化开发环境..."
	@mkdir -p $(SRC_DIR) $(REPORT_DIR) $(SCRIPTS_DIR) tools docs
	@echo "目录结构创建完成"
	@if [ ! -f $(VALIDATOR_JAR) ]; then \
		echo "请下载验证器JAR文件到 tools/ 目录"; \
	fi

.PHONY: update-validator
update-validator:
	@echo "更新验证器..."
	@cd sysml-v2-validator && mvn clean package -DskipTests
	@cp sysml-v2-validator/target/sysml-v2-validator-1.0.0.jar tools/
	@echo "验证器更新完成"

.PHONY: diagnose
diagnose:
	@echo "诊断工具状态..."
	@$(SCRIPTS_DIR)/diagnose_validator.sh

# 快速命令别名
.PHONY: v
v: validate

.PHONY: vv
vv: validate-verbose

.PHONY: vr
vr: validate-reports
```

#### 使用Makefile管理项目

```bash
# 初始化项目
make setup

# 下载验证器到tools目录
# (手动下载或通过更新命令)

# 日常验证工作
make validate          # 基本验证
make vv               # 详细验证
make vr               # 生成报告

# 质量检查
make check-all        # 完整检查
make reports          # 生成所有报告

# 工具维护
make diagnose         # 诊断工具状态
make update-validator # 更新验证器
```

### 示例12: 自动化测试和报告

#### 创建综合测试脚本 (run_validation_tests.sh)

```bash
#!/bin/bash

# SysML v2 验证器综合测试脚本
# 包含性能测试、功能测试和回归测试

set -e  # 遇到错误立即退出

# 配置
VALIDATOR_JAR="sysml-v2-validator-1.0.0.jar"
TEST_DIR="validation_tests"
REPORT_DIR="test_reports"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 创建测试目录
setup_test_environment() {
    log_info "设置测试环境..."

    mkdir -p "$TEST_DIR"/{valid_models,invalid_models,performance_tests}
    mkdir -p "$REPORT_DIR"

    # 创建有效模型测试
    create_valid_test_models

    # 创建无效模型测试
    create_invalid_test_models

    # 创建性能测试模型
    create_performance_test_models

    log_success "测试环境设置完成"
}

# 创建有效测试模型
create_valid_test_models() {
    log_info "创建有效测试模型..."

    # 简单有效模型
    cat > "$TEST_DIR/valid_models/simple_valid.sysml" << 'EOF'
package SimpleTest;

part def TestComponent {
    attribute id : Integer;
    attribute name : String;
    attribute active : Boolean;
}
EOF

    # 复杂有效模型
    cat > "$TEST_DIR/valid_models/complex_valid.sysml" << 'EOF'
package ComplexTest;

part def BaseComponent {
    attribute baseId : Integer;
    attribute baseName : String;
}

part def ExtendedComponent : BaseComponent {
    attribute extendedProperty : Real;
    attribute status : Boolean;
    port dataPort;
}

part def SystemComponent {
    part component1 : ExtendedComponent;
    part component2 : ExtendedComponent;

    connection systemConnection
        connect component1.dataPort to component2.dataPort;
}
EOF

    # 性能测试模型
    cat > "$TEST_DIR/valid_models/large_valid.sysml" << 'EOF'
package LargeTest;

part def Component {
    attribute id : Integer;
    attribute name : String;
    attribute value : Real;
    port dataPort;
}

part def LargeSystem {
EOF

    # 添加大量组件
    for i in {1..100}; do
        echo "    part component$i : Component;" >> "$TEST_DIR/valid_models/large_valid.sysml"
    done

    # 添加大量连接
    for i in {1..99}; do
        echo "    connection conn$i" >> "$TEST_DIR/valid_models/large_valid.sysml"
        echo "        connect component$i.dataPort to component$((i+1)).dataPort;" >> "$TEST_DIR/valid_models/large_valid.sysml"
    done

    echo "}" >> "$TEST_DIR/valid_models/large_valid.sysml"
}

# 创建无效测试模型
create_invalid_test_models() {
    log_info "创建无效测试模型..."

    # 语法错误模型
    cat > "$TEST_DIR/invalid_models/syntax_error.sysml" << 'EOF'
package SyntaxErrorTest;

part def InvalidComponent {
    attribute value : Real;
// 缺少闭合大括号

part def AnotherComponent {
    attribute data : String;
}
// 多余的闭合大括号
}
EOF

    # 类型错误模型
    cat > "$TEST_DIR/invalid_models/type_error.sysml" << 'EOF'
package TypeErrorTest;

part def InvalidComponent {
    attribute value : UndefinedType;  // 未定义类型
    attribute count : Unknwntype;     // 拼写错误
    attribute flag : Boolean;
}
EOF

    # 混合错误模型
    cat > "$TEST_DIR/invalid_models/mixed_errors.sysml" << 'EOF'
package MixedErrorTest;

part def Componet {                   // 拼写错误
    attribute valu : Real;             // 拼写错误
    attribute datatype : Strng;        // 拼写错误
// 缺少闭合大括号

part def AnotherComponet {            // 拼写错误
    attribute number : Intger;         // 拼写错误
}
}
EOF
}

# 创建性能测试模型
create_performance_test_models() {
    log_info "创建性能测试模型..."

    # 小文件 (< 100行)
    cat > "$TEST_DIR/performance_tests/small_model.sysml" << 'EOF'
package SmallPerformanceTest;

part def SmallComponent {
    attribute id : Integer;
    attribute name : String;
    attribute value : Real;
}
EOF

    # 中等文件 (~500行)
    cat > "$TEST_DIR/performance_tests/medium_model.sysml" << 'EOF'
package MediumPerformanceTest;

part def MediumComponent {
    attribute id : Integer;
    attribute name : String;
    attribute value : Real;
    attribute status : Boolean;
    port dataPort;
}

part def MediumSystem {
EOF

    for i in {1..50}; do
        cat >> "$TEST_DIR/performance_tests/medium_model.sysml" << EOF
    part component$i : MediumComponent;
EOF
    done

    for i in {1..49}; do
        cat >> "$TEST_DIR/performance_tests/medium_model.sysml" << EOF
    connection conn$i
        connect component$i.dataPort to component$((i+1)).dataPort;
EOF
    done

    echo "}" >> "$TEST_DIR/performance_tests/medium_model.sysml"
}

# 功能测试
run_functional_tests() {
    log_info "运行功能测试..."

    local test_results="$REPORT_DIR/functional_test_results_$TIMESTAMP.txt"
    echo "=== 功能测试结果 ===" > "$test_results"
    echo "时间: $(date)" >> "$test_results"
    echo "" >> "$test_results"

    local total_tests=0
    local passed_tests=0

    # 测试有效模型
    log_info "测试有效模型..."
    for file in "$TEST_DIR/valid_models"/*.sysml; do
        ((total_tests++))
        local filename=$(basename "$file")

        if java -jar "$VALIDATOR_JAR" -q "$file" 2>/dev/null; then
            ((passed_tests++))
            echo "✅ $filename - 通过" | tee -a "$test_results"
        else
            echo "❌ $filename - 失败" | tee -a "$test_results"
        fi
    done

    # 测试无效模型
    log_info "测试无效模型..."
    for file in "$TEST_DIR/invalid_models"/*.sysml; do
        ((total_tests++))
        local filename=$(basename "$file")

        # 无效模型应该验证失败
        if ! java -jar "$VALIDATOR_JAR" -q "$file" 2>/dev/null; then
            ((passed_tests++))
            echo "✅ $filename - 正确检测到错误" | tee -a "$test_results"
        else
            echo "❌ $filename - 未能检测到错误" | tee -a "$test_results"
        fi
    done

    # 计算通过率
    local pass_rate=$(( passed_tests * 100 / total_tests ))
    echo "" >> "$test_results"
    echo "功能测试总结:" >> "$test_results"
    echo "  总测试数: $total_tests" >> "$test_results"
    echo "  通过测试: $passed_tests" >> "$test_results"
    echo "  通过率: $pass_rate%" >> "$test_results"

    if [ $pass_rate -ge 90 ]; then
        log_success "功能测试通过 ($pass_rate%)"
    else
        log_error "功能测试失败 ($pass_rate%)"
    fi
}

# 性能测试
run_performance_tests() {
    log_info "运行性能测试..."

    local perf_results="$REPORT_DIR/performance_test_results_$TIMESTAMP.txt"
    echo "=== 性能测试结果 ===" > "$perf_results"
    echo "时间: $(date)" >> "$perf_results"
    echo "" >> "$perf_results"

    # 测试启动时间
    log_info "测试启动时间..."
    local startup_times=()
    for i in {1..5}; do
        local start_time=$(date +%s.%N)
        java -jar "$VALIDATOR_JAR" --version > /dev/null 2>&1
        local end_time=$(date +%s.%N)
        local startup_time=$(echo "$end_time - $start_time" | bc -l)
        startup_times+=($startup_time)
    done

    # 计算平均启动时间
    local avg_startup=0
    for time in "${startup_times[@]}"; do
        avg_startup=$(echo "$avg_startup + $time" | bc -l)
    done
    avg_startup=$(echo "scale=3; $avg_startup / ${#startup_times[@]}" | bc -l)

    echo "启动时间测试:" >> "$perf_results"
    echo "  平均启动时间: ${avg_startup}秒" >> "$perf_results"

    if (( $(echo "$avg_startup < 2.0" | bc -l) )); then
        log_success "启动时间测试通过 (${avg_startup}秒)"
    else
        log_warning "启动时间较慢 (${avg_startup}秒)"
    fi

    # 测试文件解析性能
    log_info "测试文件解析性能..."
    echo "" >> "$perf_results"
    echo "文件解析性能测试:" >> "$perf_results"

    for file in "$TEST_DIR/performance_tests"/*.sysml; do
        local filename=$(basename "$file")
        local file_size=$(stat -f%z "$file" 2>/dev/null || stat -c%s "$file" 2>/dev/null)

        local start_time=$(date +%s.%N)
        java -jar "$VALIDATOR_JAR" -q "$file" > /dev/null 2>&1
        local end_time=$(date +%s.%N)
        local parse_time=$(echo "$end_time - $start_time" | bc -l)

        echo "  $filename:" >> "$perf_results"
        echo "    文件大小: $file_size 字节" >> "$perf_results"
        echo "    解析时间: ${parse_time}秒" >> "$perf_results"

        if (( $(echo "$parse_time < 1.0" | bc -l) )); then
            log_success "$filename 解析性能良好 (${parse_time}秒)"
        else
            log_warning "$filename 解析较慢 (${parse_time}秒)"
        fi
    done
}

# 回归测试
run_regression_tests() {
    log_info "运行回归测试..."

    local regression_results="$REPORT_DIR/regression_test_results_$TIMESTAMP.txt"
    echo "=== 回归测试结果 ===" > "$regression_results"
    echo "时间: $(date)" >> "$regression_results"
    echo "" >> "$regression_results"

    # 这里可以添加与之前版本的对比测试
    # 暂时记录当前版本的性能基线
    echo "当前版本基线测试:" >> "$regression_results"

    # 基本功能验证
    if java -jar "$VALIDATOR_JAR" --version > /dev/null 2>&1; then
        echo "✅ 版本命令正常" | tee -a "$regression_results"
    else
        echo "❌ 版本命令失败" | tee -a "$regression_results"
    fi

    if java -jar "$VALIDATOR_JAR" --help > /dev/null 2>&1; then
        echo "✅ 帮助命令正常" | tee -a "$regression_results"
    else
        echo "❌ 帮助命令失败" | tee -a "$regression_results"
    fi

    log_success "回归测试完成"
}

# 生成测试报告
generate_test_report() {
    log_info "生成测试报告..."

    local summary_report="$REPORT_DIR/test_summary_$TIMESTAMP.txt"
    cat > "$summary_report" << EOF
=== SysML v2 验证器测试汇总报告 ===
测试时间: $(date)
测试环境: $(uname -a)
Java版本: $(java -version 2>&1 | head -n 1)

测试范围:
- 功能测试: 验证基本验证功能
- 性能测试: 验证启动和解析性能
- 回归测试: 验证版本稳定性

详细报告:
- 功能测试: functional_test_results_$TIMESTAMP.txt
- 性能测试: performance_test_results_$TIMESTAMP.txt
- 回归测试: regression_test_results_$TIMESTAMP.txt

建议:
1. 定期运行此测试脚本
2. 关注性能变化趋势
3. 及时修复发现的问题
4. 在发布前进行完整测试

EOF

    log_success "测试报告已生成: $summary_report"
}

# 清理函数
cleanup() {
    log_info "清理测试环境..."
    # 保留测试文件用于调试，可选清理
    # rm -rf "$TEST_DIR"
    log_info "清理完成"
}

# 主函数
main() {
    log_info "开始SysML v2 验证器综合测试..."
    echo ""

    # 设置测试环境
    setup_test_environment
    echo ""

    # 运行测试
    run_functional_tests
    echo ""

    run_performance_tests
    echo ""

    run_regression_tests
    echo ""

    # 生成报告
    generate_test_report
    echo ""

    # 清理
    cleanup

    log_success "综合测试完成！"
    echo "详细报告请查看: $REPORT_DIR"
}

# 错误处理
trap 'log_error "测试过程中发生错误，请检查日志"; exit 1' ERR

# 运行主函数
main "$@"
```

#### 运行综合测试

```bash
# 给脚本执行权限
chmod +x run_validation_tests.sh

# 运行完整测试
./run_validation_tests.sh

# 查看测试结果
ls -la test_reports/
cat test_reports/test_summary_*.txt
```

---

这个详细的使用示例和最佳实践文档涵盖了SysML v2验证器的各种使用场景，从基础的模型验证到高级的性能优化和CI/CD集成。通过这些示例和最佳实践，用户可以充分利用验证器的功能，将其有效集成到开发工作流中。