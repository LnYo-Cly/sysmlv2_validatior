# SysML v2 Validator 安装配置和部署指南

## 目录

1. [系统要求](#系统要求)
2. [安装方式](#安装方式)
3. [详细安装步骤](#详细安装步骤)
4. [配置说明](#配置说明)
5. [部署方案](#部署方案)
6. [环境集成](#环境集成)
7. [故障排除](#故障排除)
8. [维护和更新](#维护和更新)

## 系统要求

### 硬件要求

| 组件 | 最低要求 | 推荐配置 | 说明 |
|------|----------|----------|------|
| **CPU** | 双核 1.5GHz | 四核 2.0GHz+ | 解析性能与CPU核心数相关 |
| **内存** | 256MB | 512MB+ | 大文件处理需要更多内存 |
| **磁盘空间** | 50MB | 100MB+ | 包含JAR文件和日志 |
| **网络** | 可选 | 可选 | 仅下载时需要 |

### 软件要求

#### 必需软件

- **Java JDK**: 17或更高版本
- **操作系统**: Windows 10+, Linux (Ubuntu 18.04+, CentOS 7+), macOS 10.15+

#### 可选软件

- **Maven 3.6+**: 从源码构建时需要
- **Git 2.0+**: 版本控制
- **文本编辑器/IDE**: 编辑SysML文件

#### Java版本兼容性

| Java版本 | 支持状态 | 说明 |
|----------|----------|------|
| Java 8 | ❌ 不支持 | 缺少必要特性 |
| Java 11 | ❌ 不支持 | 缺少必要特性 |
| **Java 17** | ✅ 完全支持 | **推荐版本** |
| Java 21 | ✅ 完全支持 | 最新LTS版本 |
| Java 22+ | ✅ 预期支持 | 可能需要测试 |

## 安装方式

### 方式1: 直接下载JAR文件（推荐）

**适用场景**: 快速部署、简单使用、无需自定义

**优点**:
- 安装简单，即下即用
- 无需构建环境
- 版本稳定

**缺点**:
- 无法自定义功能
- 依赖官方发布

### 方式2: 从源码构建

**适用场景**: 需要自定义功能、开发调试、学习研究

**优点**:
- 可修改源码
- 最新功能和修复
- 完全控制构建过程

**缺点**:
- 需要构建环境
- 构建时间较长
- 可能出现编译问题

### 方式3: 包管理器安装

**适用场景**: 系统集成、自动化部署

**优点**:
- 版本管理自动化
- 依赖处理简化
- 系统集成友好

**缺点**:
- 依赖包管理器支持
- 更新可能滞后

## 详细安装步骤

### 方式1: 直接下载JAR文件

#### 步骤1: 验证Java环境

```bash
# 检查Java版本
java -version

# 预期输出示例:
# openjdk version "17.0.2" 2022-01-18
# OpenJDK Runtime Environment (build 17.0.2+8)
# OpenJDK 64-Bit Server VM (build 17.0.2+8, mixed mode, sharing)

# 检查JAVA_HOME环境变量
echo $JAVA_HOME

# 如果JAVA_HOME未设置，设置它
export JAVA_HOME=$(dirname $(dirname $(readlink -f $(which java))))
```

#### 步骤2: 下载验证器JAR文件

**选项A: 从官方发布页面下载**

```bash
# 创建安装目录
mkdir -p ~/sysml-validator
cd ~/sysml-validator

# 下载最新版本（替换实际URL）
wget https://releases.example.com/sysml-v2-validator-1.0.0.jar

# 或者使用curl
curl -L -o sysml-v2-validator-1.0.0.jar \
  https://releases.example.com/sysml-v2-validator-1.0.0.jar

# 验证文件完整性（如果提供了校验和）
sha256sum sysml-v2-validator-1.0.0.jar
```

**选项B: 从Maven中央仓库下载**

```bash
# 使用Maven下载依赖
mvn dependency:get \
  -Dartifact=com.sysmlvalidator:sysml-v2-validator:1.0.0 \
  -Ddest=~/sysml-validator/

# 查找下载的JAR文件
find ~/.m2/repository -name "sysml-v2-validator-1.0.0.jar" \
  -exec cp {} ~/sysml-validator/ \;
```

#### 步骤3: 验证安装

```bash
# 测试JAR文件
java -jar sysml-v2-validator-1.0.0.jar --version

# 预期输出:
# SysML v2 Validator v1.0.0
# Built: 2025-11-08
# Java: 17.0.2

# 测试帮助信息
java -jar sysml-v2-validator-1.0.0.jar --help

# 创建测试文件验证功能
echo 'package Test;
part def TestPart {
    attribute value : Real;
}' > test.sysml

java -jar sysml-v2-validator-1.0.0.jar test.sysml

# 清理测试文件
rm test.sysml
```

#### 步骤4: 配置环境（可选）

```bash
# 创建启动脚本
cat > ~/sysml-validator/sysml-validate << 'EOF'
#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
java -jar "$SCRIPT_DIR/sysml-v2-validator-1.0.0.jar" "$@"
EOF

chmod +x ~/sysml-validator/sysml-validate

# 添加到PATH
echo 'export PATH="$HOME/sysml-validator:$PATH"' >> ~/.bashrc
source ~/.bashrc

# 现在可以直接使用
sysml-validate --version
```

### 方式2: 从源码构建

#### 步骤1: 安装构建依赖

**安装Java JDK**

```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk maven git

# CentOS/RHEL
sudo yum install java-17-openjdk-devel maven git

# macOS (使用Homebrew)
brew install openjdk@17 maven git

# Windows (使用Chocolatey)
choco install openjdk maven git
```

**验证安装**

```bash
# 验证Java
java -version
javac -version

# 验证Maven
mvn --version

# 验证Git
git --version
```

#### 步骤2: 克隆源码仓库

```bash
# 克隆项目（替换实际仓库地址）
git clone https://github.com/example/sysml-v2-validator.git
cd sysml-v2-validator

# 查看项目结构
ls -la
```

#### 步骤3: 构建项目

```bash
# 清理并编译
mvn clean compile

# 运行测试
mvn test

# 打包JAR文件
mvn package -DskipTests

# 验证构建结果
ls -la target/
# 应该看到 sysml-v2-validator-1.0.0.jar 文件
```

#### 步骤4: 测试构建结果

```bash
# 测试JAR文件
java -jar target/sysml-v2-validator-1.0.0.jar --version

# 运行基本测试
echo 'package Test;
part def TestPart {
    attribute value : Real;
}' > test.sysml

java -jar target/sysml-v2-validator-1.0.0.jar test.sysml

rm test.sysml
```

#### 步骤5: 安装到系统（可选）

```bash
# 创建系统安装目录
sudo mkdir -p /opt/sysml-validator
sudo cp target/sysml-v2-validator-1.0.0.jar /opt/sysml-validator/

# 创建系统命令
sudo cat > /usr/local/bin/sysml-validate << 'EOF'
#!/bin/bash
java -jar /opt/sysml-validator/sysml-v2-validator-1.0.0.jar "$@"
EOF

sudo chmod +x /usr/local/bin/sysml-validate

# 测试系统安装
sysml-validate --version
```

### 方式3: 使用Docker部署

#### 步骤1: 创建Dockerfile

```dockerfile
# Dockerfile
FROM openjdk:17-jdk-slim

# 安装必要的包
RUN apt-get update && apt-get install -y \
    curl \
    && rm -rf /var/lib/apt/lists/*

# 创建应用目录
WORKDIR /app

# 复制JAR文件
COPY sysml-v2-validator-1.0.0.jar app.jar

# 创建运行用户
RUN useradd -r -s /bin/false sysml

# 更改文件所有者
RUN chown -R sysml:sysml /app

# 切换到运行用户
USER sysml

# 暴露卷
VOLUME ["/data"]

# 设置入口点
ENTRYPOINT ["java", "-jar", "app.jar"]

# 默认命令
CMD ["--help"]
```

#### 步骤2: 构建Docker镜像

```bash
# 构建镜像
docker build -t sysml-validator:1.0.0 .

# 验证镜像
docker images sysml-validator
```

#### 步骤3: 运行Docker容器

```bash
# 基本运行
docker run --rm sysml-validator:1.0.0 --version

# 挂载目录进行验证
docker run --rm \
  -v $(pwd)/models:/data \
  sysml-validator:1.0.0 /data/model.sysml

# 交互式使用
docker run -it --rm \
  -v $(pwd):/workspace \
  -w /workspace \
  sysml-validator:1.0.0 bash
```

## 配置说明

### 环境变量配置

#### Java相关配置

```bash
# 设置Java堆内存
export JAVA_OPTS="-Xmx512m -Xms256m"

# 设置Java_HOME
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk

# 添加到启动脚本
java $JAVA_OPTS -jar sysml-v2-validator-1.0.0.jar "$@"
```

#### 验证器相关配置

```bash
# 验证器主目录
export SYSML_VALIDATOR_HOME=/opt/sysml-validator

# 配置文件路径
export SYSML_VALIDATOR_CONFIG=$SYSML_VALIDATOR_HOME/config.properties

# 日志级别
export SYSML_VALIDATOR_LOG_LEVEL=INFO
```

### 配置文件设置

#### 创建配置文件 (config.properties)

```properties
# SysML v2 Validator 配置文件

# 基本设置
validator.version=1.0.0
validator.name=SysML v2 Validator

# 性能设置
memory.max=512m
memory.initial=256m
parser.threads=4

# 系统库设置
system.library.path=/opt/sysml-validator/libraries
system.library.cache=true

# 错误报告设置
error.report.verbose=true
error.report.context.lines=3
error.suggestions.max=5

# 日志设置
log.level=INFO
log.file=/var/log/sysml-validator.log
log.max.size=10MB
log.max.files=5

# 输出设置
output.encoding=UTF-8
output.timestamp=true
output.statistics=true
```

#### 使用配置文件

```bash
# 创建启动脚本使用配置文件
cat > sysml-validate-configured << 'EOF'
#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CONFIG_FILE="$SCRIPT_DIR/config.properties"

if [ -f "$CONFIG_FILE" ]; then
    java -jar "$SCRIPT_DIR/sysml-v2-validator-1.0.0.jar" \
         --config="$CONFIG_FILE" "$@"
else
    echo "配置文件未找到: $CONFIG_FILE"
    exit 1
fi
EOF

chmod +x sysml-validate-configured
```

### 系统库配置

#### 自定义系统库目录

```bash
# 创建自定义库目录
mkdir -p ~/sysml-validator/custom-libraries

# 添加自定义类型定义
cat > ~/sysml-validator/custom-libraries/CustomTypes.sysml << 'EOF'
package CustomLibraries;

// 自定义数据类型
part def CustomDataType {
    attribute customProperty : Real;
    attribute customName : String;
}

// 自定义端口类型
port def CustomPort {
    in attribute inputSignal : Real;
    out attribute outputSignal : Real;
}
EOF

# 配置验证器使用自定义库
java -jar sysml-v2-validator-1.0.0.jar \
     --library-path ~/sysml-validator/custom-libraries \
     model.sysml
```

## 部署方案

### 方案1: 单机部署

#### 目录结构

```
/opt/sysml-validator/
├── bin/
│   ├── sysml-validate
│   └── sysml-validate-configured
├── lib/
│   └── sysml-v2-validator-1.0.0.jar
├── config/
│   └── config.properties
├── libraries/
│   ├── standard/
│   └── custom/
├── logs/
├── examples/
└── docs/
```

#### 部署脚本

```bash
#!/bin/bash
# deploy-single-machine.sh

set -e

# 配置变量
INSTALL_DIR="/opt/sysml-validator"
JAR_FILE="sysml-v2-validator-1.0.0.jar"
CONFIG_FILE="config.properties"
SERVICE_USER="sysml"

echo "开始单机部署..."

# 检查权限
if [ "$EUID" -ne 0 ]; then
    echo "请使用sudo运行此脚本"
    exit 1
fi

# 创建系统用户
if ! id "$SERVICE_USER" &>/dev/null; then
    useradd -r -s /bin/false -d $INSTALL_DIR $SERVICE_USER
    echo "创建用户: $SERVICE_USER"
fi

# 创建目录结构
echo "创建目录结构..."
mkdir -p $INSTALL_DIR/{bin,lib,config,libraries,logs,examples,docs}
mkdir -p $INSTALL_DIR/libraries/{standard,custom}

# 复制文件
echo "复制文件..."
cp $JAR_FILE $INSTALL_DIR/lib/
cp $CONFIG_FILE $INSTALL_DIR/config/
cp *.md $INSTALL_DIR/docs/

# 创建启动脚本
echo "创建启动脚本..."
cat > $INSTALL_DIR/bin/sysml-validate << 'EOF'
#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
INSTALL_DIR="$(dirname "$SCRIPT_DIR")"
JAVA_OPTS="-Xmx512m -Xms256m"

java $JAVA_OPTS \
     -jar "$INSTALL_DIR/lib/sysml-v2-validator-1.0.0.jar" \
     --config="$INSTALL_DIR/config/config.properties" \
     "$@"
EOF

chmod +x $INSTALL_DIR/bin/sysml-validate

# 设置权限
echo "设置权限..."
chown -R $SERVICE_USER:$SERVICE_USER $INSTALL_DIR
chmod +x $INSTALL_DIR/bin/*

# 创建系统链接
echo "创建系统命令..."
ln -sf $INSTALL_DIR/bin/sysml-validate /usr/local/bin/

# 创建日志目录
mkdir -p /var/log/sysml-validator
chown $SERVICE_USER:$SERVICE_USER /var/log/sysml-validator

# 创建systemd服务（可选）
cat > /etc/systemd/system/sysml-validator.service << EOF
[Unit]
Description=SysML v2 Validator Service
After=network.target

[Service]
Type=simple
User=$SERVICE_USER
ExecStart=$INSTALL_DIR/lib/sysml-v2-validator-1.0.0.jar --server
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable sysml-validator

echo "单机部署完成！"
echo "安装目录: $INSTALL_DIR"
echo "命令: sysml-validate"
echo "服务: systemctl start sysml-validator"
```

### 方案2: 容器化部署

#### Docker Compose配置

```yaml
# docker-compose.yml
version: '3.8'

services:
  sysml-validator:
    build:
      context: .
      dockerfile: Dockerfile
    image: sysml-validator:1.0.0
    container_name: sysml-validator
    restart: unless-stopped

    ports:
      - "8080:8080"  # 如果提供Web服务

    volumes:
      - ./models:/data/models:ro
      - ./libraries:/app/libraries:ro
      - ./config:/app/config:ro
      - ./logs:/app/logs

    environment:
      - JAVA_OPTS=-Xmx512m -Xms256m
      - SYSML_VALIDATOR_LOG_LEVEL=INFO

    networks:
      - sysml-network

    healthcheck:
      test: ["CMD", "java", "-jar", "app.jar", "--version"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s

networks:
  sysml-network:
    driver: bridge

volumes:
  sysml-logs:
    driver: local
```

#### 部署脚本

```bash
#!/bin/bash
# deploy-docker.sh

set -e

echo "开始Docker部署..."

# 检查Docker
if ! command -v docker &> /dev/null; then
    echo "Docker未安装，请先安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

# 创建必要目录
mkdir -p {models,libraries,config,logs}

# 复制配置文件
if [ ! -f config/config.properties ]; then
    cp config.properties.example config/config.properties
fi

# 构建镜像
echo "构建Docker镜像..."
docker-compose build

# 启动服务
echo "启动服务..."
docker-compose up -d

# 检查服务状态
echo "检查服务状态..."
docker-compose ps

# 显示日志
echo "显示日志..."
docker-compose logs -f sysml-validator

echo "Docker部署完成！"
echo "管理命令:"
echo "  查看状态: docker-compose ps"
echo "  查看日志: docker-compose logs -f"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart"
```

### 方案3: Kubernetes部署

#### Kubernetes配置文件

```yaml
# k8s-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: sysml-validator
  namespace: sysml-tools
  labels:
    app: sysml-validator
spec:
  replicas: 2
  selector:
    matchLabels:
      app: sysml-validator
  template:
    metadata:
      labels:
        app: sysml-validator
    spec:
      containers:
      - name: sysml-validator
        image: sysml-validator:1.0.0
        imagePullPolicy: Always
        ports:
        - containerPort: 8080
        env:
        - name: JAVA_OPTS
          value: "-Xmx512m -Xms256m"
        - name: SYSML_VALIDATOR_LOG_LEVEL
          value: "INFO"
        resources:
          requests:
            memory: "256Mi"
            cpu: "250m"
          limits:
            memory: "512Mi"
            cpu: "500m"
        volumeMounts:
        - name: config-volume
          mountPath: /app/config
          readOnly: true
        - name: libraries-volume
          mountPath: /app/libraries
          readOnly: true
        livenessProbe:
          exec:
            command:
            - java
            - -jar
            - app.jar
            - --version
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          exec:
            command:
            - java
            - -jar
            - app.jar
            - --help
          initialDelaySeconds: 5
          periodSeconds: 5
      volumes:
      - name: config-volume
        configMap:
          name: sysml-validator-config
      - name: libraries-volume
        configMap:
          name: sysml-validator-libraries

---
apiVersion: v1
kind: Service
metadata:
  name: sysml-validator-service
  namespace: sysml-tools
spec:
  selector:
    app: sysml-validator
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
  type: ClusterIP

---
apiVersion: v1
kind: ConfigMap
metadata:
  name: sysml-validator-config
  namespace: sysml-tools
data:
  config.properties: |
    validator.version=1.0.0
    memory.max=512m
    memory.initial=256m
    log.level=INFO
    error.report.verbose=true
```

#### Kubernetes部署脚本

```bash
#!/bin/bash
# deploy-k8s.sh

set -e

NAMESPACE="sysml-tools"
K8S_DIR="k8s"

echo "开始Kubernetes部署..."

# 检查kubectl
if ! command -v kubectl &> /dev/null; then
    echo "kubectl未安装，请先安装kubectl"
    exit 1
fi

# 检查集群连接
if ! kubectl cluster-info &> /dev/null; then
    echo "无法连接到Kubernetes集群"
    exit 1
fi

# 创建命名空间
echo "创建命名空间..."
kubectl create namespace $NAMESPACE --dry-run=client -o yaml | kubectl apply -f -

# 应用配置
echo "应用配置..."
kubectl apply -f $K8S_DIR/

# 检查部署状态
echo "检查部署状态..."
kubectl get pods -n $NAMESPACE
kubectl get services -n $NAMESPACE

# 等待部署完成
echo "等待部署完成..."
kubectl wait --for=condition=available --timeout=300s deployment/sysml-validator -n $NAMESPACE

# 显示访问信息
echo "部署完成！"
echo "获取Pod信息:"
kubectl get pods -n $NAMESPACE -l app=sysml-validator

echo "获取服务信息:"
kubectl get services -n $NAMESPACE

echo "获取日志:"
kubectl logs -n $NAMESPACE -l app=sysml-validator --tail=10
```

## 环境集成

### IDE集成

#### IntelliJ IDEA集成

1. **安装插件**
   - 打开 File → Settings → Plugins
   - 搜索并安装 "SysML" 插件（如果可用）
   - 或者安装 "External Tools" 插件

2. **配置外部工具**
   - 打开 File → Settings → Tools → External Tools
   - 点击 + 添加新工具
   - 配置如下：
     ```
     Name: SysML Validator
     Program: java
     Arguments: -jar /path/to/sysml-v2-validator-1.0.0.jar $File$
     Working directory: $ProjectFileDir$
     ```
   - 设置显示输出
   - 保存配置

3. **创建快捷键**
   - 打开 File → Settings → Keymap
   - 搜索 "SysML Validator"
   - 设置快捷键（如 Ctrl+Alt+V）

4. **使用方法**
   - 在SysML文件中右键
   - 选择 External Tools → SysML Validator
   - 或者使用设置的快捷键

#### VS Code集成

1. **安装扩展**
   - 打开扩展市场
   - 搜索 "SysML" 相关扩展
   - 安装 "SysML Language Support"（如果可用）

2. **配置任务**
   - 创建 `.vscode/tasks.json`:
   ```json
   {
       "version": "2.0.0",
       "tasks": [
           {
               "label": "Validate SysML",
               "type": "shell",
               "command": "java",
               "args": [
                   "-jar",
                   "/path/to/sysml-v2-validator-1.0.0.jar",
                   "${file}"
               ],
               "group": "build",
               "presentation": {
                   "echo": true,
                   "reveal": "always",
                   "focus": false,
                   "panel": "shared"
               },
               "problemMatcher": []
           }
       ]
   }
   ```

3. **创建快捷键**
   - 创建 `.vscode/keybindings.json`:
   ```json
   [
       {
           "key": "ctrl+alt+v",
           "command": "workbench.action.tasks.runTask",
           "args": "Validate SysML"
       }
   ]
   ```

### Git集成

#### Pre-commit Hook

```bash
#!/bin/sh
# .git/hooks/pre-commit

VALIDATOR_JAR="sysml-v2-validator-1.0.0.jar"
FAILED_FILES=()

# 查找暂存的SysML文件
sysml_files=$(git diff --cached --name-only --diff-filter=ACM | grep '\.sysml$')

if [ -n "$sysml_files" ]; then
    echo "验证SysML文件..."

    for file in $sysml_files; do
        if [ -f "$file" ]; then
            if ! java -jar "$VALIDATOR_JAR" -q "$file" 2>/dev/null; then
                FAILED_FILES+=("$file")
                echo "❌ $file"
            else
                echo "✅ $file"
            fi
        fi
    done

    if [ ${#FAILED_FILES[@]} -gt 0 ]; then
        echo ""
        echo "以下文件验证失败:"
        for file in "${FAILED_FILES[@]}"; do
            echo "  - $file"
        done
        echo ""
        echo "请修复错误后重新提交。"
        exit 1
    fi
fi

exit 0
```

#### GitLab CI集成

```yaml
# .gitlab-ci.yml
stages:
  - validate
  - test

sysml_validation:
  stage: validate
  image: openjdk:17-jdk-slim
  script:
    - apt-get update && apt-get install -y wget
    - wget -q https://releases.example.com/sysml-v2-validator-1.0.0.jar
    - find . -name "*.sysml" -exec java -jar sysml-v2-validator-1.0.0.jar {} \;
  artifacts:
    reports:
      junit: validation-results.xml
    paths:
      - "*.log"
    expire_in: 1 week
  only:
    - merge_requests
    - main
    - develop
```

### CI/CD流水线集成

#### Jenkins Pipeline

```groovy
pipeline {
    agent any

    tools {
        maven 'Maven 3.9'
        jdk 'JDK 17'
    }

    environment {
        VALIDATOR_JAR = 'sysml-v2-validator-1.0.0.jar'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Download Validator') {
            steps {
                sh 'wget -q https://releases.example.com/${VALIDATOR_JAR}'
            }
        }

        stage('Validate SysML') {
            steps {
                script {
                    def sysmlFiles = findFiles(glob: '**/*.sysml')
                    if (sysmlFiles) {
                        sysmlFiles.each { file ->
                            sh "java -jar ${VALIDATOR_JAR} -q ${file}"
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
            archiveArtifacts artifacts: '*.log', allowEmptyArchive: true
        }
        success {
            echo 'SysML验证成功'
        }
        failure {
            echo 'SysML验证失败'
        }
    }
}
```

## 故障排除

### 常见安装问题

#### 问题1: Java版本不兼容

**错误信息**:
```
UnsupportedClassVersionError: com/sysmlvalidator/SysMLValidator has been compiled by a more recent version of the Java Runtime (class file version 61.0), this version of the Java Runtime only recognizes class file versions up to 55.0
```

**解决方案**:
```bash
# 检查当前Java版本
java -version

# 安装Java 17
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk

# 设置默认Java版本
sudo update-alternatives --config java

# 验证版本
java -version
```

#### 问题2: 内存不足

**错误信息**:
```
OutOfMemoryError: Java heap space
```

**解决方案**:
```bash
# 增加堆内存
java -Xmx1g -jar sysml-v2-validator-1.0.0.jar model.sysml

# 或者修改环境变量
export JAVA_OPTS="-Xmx1g -Xms512m"
```

#### 问题3: 文件权限问题

**错误信息**:
```
FileNotFoundException: sysml-v2-validator-1.0.0.jar (Permission denied)
```

**解决方案**:
```bash
# 检查文件权限
ls -la sysml-v2-validator-1.0.0.jar

# 添加执行权限
chmod +x sysml-v2-validator-1.0.0.jar

# 或者修改文件所有者
sudo chown $USER:$USER sysml-v2-validator-1.0.0.jar
```

#### 问题4: 系统库加载失败

**错误信息**:
``系统库加载失败: 无法找到系统库目录`

**解决方案**:
```bash
# 检查系统库目录
ls -la lib/

# 重新打包项目确保包含系统库
mvn clean package -DskipTests

# 或者手动指定系统库路径
java -jar sysml-v2-validator-1.0.0.jar \
     --library-path /path/to/libraries \
     model.sysml
```

### 运行时问题

#### 问题1: 大文件处理缓慢

**症状**: 处理大型SysML文件时响应缓慢

**解决方案**:
```bash
# 增加内存分配
java -Xmx2g -jar sysml-v2-validator-1.0.0.jar large_model.sysml

# 使用静默模式减少输出
java -jar sysml-v2-validator-1.0.0.jar -q large_model.sysml

# 分批处理大文件
split -l 1000 large_model.sysml part_
for part in part_*; do
    java -jar sysml-v2-validator-1.0.0.jar -q "$part"
done
```

#### 问题2: 编码问题

**症状**: 中文字符显示乱码

**解决方案**:
```bash
# 设置字符编码
export JAVA_OPTS="-Dfile.encoding=UTF-8"

# 或者
java -Dfile.encoding=UTF-8 -jar sysml-v2-validator-1.0.0.jar model.sysml
```

#### 问题3: 网络问题

**症状**: 无法下载依赖或更新

**解决方案**:
```bash
# 使用代理
export http_proxy=http://proxy.example.com:8080
export https_proxy=http://proxy.example.com:8080

# 或者配置Maven代理
# 在 ~/.m2/settings.xml 中配置代理设置
```

### 诊断工具

#### 系统诊断脚本

```bash
#!/bin/bash
# diagnose.sh - 系统诊断脚本

echo "=== SysML v2 Validator 系统诊断 ==="
echo ""

# 1. 系统信息
echo "1. 系统信息:"
echo "   操作系统: $(uname -s)"
echo "   架构: $(uname -m)"
echo "   内核版本: $(uname -r)"
echo ""

# 2. Java环境
echo "2. Java环境:"
if command -v java &> /dev/null; then
    java -version 2>&1 | head -2
    echo "   JAVA_HOME: ${JAVA_HOME:-未设置}"
else
    echo "   ❌ Java未安装"
fi
echo ""

# 3. 内存信息
echo "3. 内存信息:"
if command -v free &> /dev/null; then
    free -h
else
    echo "   无法获取内存信息"
fi
echo ""

# 4. 磁盘空间
echo "4. 磁盘空间:"
df -h . | tail -1
echo ""

# 5. 验证器状态
echo "5. 验证器状态:"
if [ -f "sysml-v2-validator-1.0.0.jar" ]; then
    echo "   ✅ JAR文件存在"

    # 测试基本功能
    if java -jar sysml-v2-validator-1.0.0.jar --version &> /dev/null; then
        echo "   ✅ 基本功能正常"
    else
        echo "   ❌ 基本功能异常"
    fi
else
    echo "   ❌ JAR文件不存在"
fi
echo ""

echo "诊断完成！"
```

## 维护和更新

### 版本管理

#### 检查当前版本

```bash
# 查看当前版本
java -jar sysml-v2-validator-1.0.0.jar --version

# 查看详细版本信息
java -jar sysml-v2-validator-1.0.0.jar --version --verbose
```

#### 更新到新版本

```bash
#!/bin/bash
# update-validator.sh

set -e

CURRENT_VERSION="1.0.0"
NEW_VERSION="1.1.0"  # 设置新版本号

echo "更新SysML v2验证器从 $CURRENT_VERSION 到 $NEW_VERSION"

# 备份当前版本
echo "备份当前版本..."
cp sysml-v2-validator-$CURRENT_VERSION.jar sysml-v2-validator-$CURRENT_VERSION.jar.backup

# 下载新版本
echo "下载新版本..."
wget -q https://releases.example.com/sysml-v2-validator-$NEW_VERSION.jar

# 验证新版本
echo "验证新版本..."
if java -jar sysml-v2-validator-$NEW_VERSION.jar --version &> /dev/null; then
    echo "✅ 新版本验证成功"

    # 更新系统链接（如果存在）
    if [ -L /usr/local/bin/sysml-validate ]; then
        sudo sed -i "s/$CURRENT_VERSION/$NEW_VERSION/g" /usr/local/bin/sysml-validate
    fi

    echo "更新完成！"
else
    echo "❌ 新版本验证失败，回滚..."
    mv sysml-v2-validator-$CURRENT_VERSION.jar.backup sysml-v2-validator-$CURRENT_VERSION.jar
    exit 1
fi
```

### 定期维护

#### 日志清理

```bash
#!/bin/bash
# cleanup-logs.sh

LOG_DIR="/var/log/sysml-validator"
RETENTION_DAYS=30

echo "清理超过 $RETENTION_DAYS 天的日志文件..."

if [ -d "$LOG_DIR" ]; then
    find "$LOG_DIR" -name "*.log" -mtime +$RETENTION_DAYS -delete
    echo "日志清理完成"
else
    echo "日志目录不存在: $LOG_DIR"
fi
```

#### 性能监控

```bash
#!/bin/bash
# monitor-performance.sh

LOG_FILE="/var/log/sysml-validator/performance.log"
mkdir -p $(dirname "$LOG_FILE")

# 监控函数
monitor_validation() {
    local file="$1"
    local start_time=$(date +%s.%N)

    java -jar sysml-v2-validator-1.0.0.jar -q "$file" > /dev/null 2>&1

    local end_time=$(date +%s.%N)
    local duration=$(echo "$end_time - $start_time" | bc -l)

    echo "$(date),$file,$duration" >> "$LOG_FILE"
}

# 监控指定目录中的文件
MONITOR_DIR="${1:-./models}"

find "$MONITOR_DIR" -name "*.sysml" | while read file; do
    monitor_validation "$file"
done

echo "性能监控完成，结果保存到: $LOG_FILE"
```

### 备份和恢复

#### 备份脚本

```bash
#!/bin/bash
# backup-validator.sh

BACKUP_DIR="/backup/sysml-validator"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="$BACKUP_DIR/validator_backup_$TIMESTAMP.tar.gz"

echo "创建备份: $BACKUP_FILE"

# 创建备份目录
mkdir -p "$BACKUP_DIR"

# 备份文件
tar -czf "$BACKUP_FILE" \
    sysml-v2-validator-1.0.0.jar \
    config.properties \
    libraries/ \
    docs/ \
    examples/

# 验证备份
if [ -f "$BACKUP_FILE" ]; then
    echo "✅ 备份创建成功: $BACKUP_FILE"

    # 清理旧备份（保留最近10个）
    ls -t "$BACKUP_DIR"/validator_backup_*.tar.gz | tail -n +11 | xargs rm -f
    echo "旧备份清理完成"
else
    echo "❌ 备份创建失败"
    exit 1
fi
```

#### 恢复脚本

```bash
#!/bin/bash
# restore-validator.sh

if [ $# -ne 1 ]; then
    echo "用法: $0 <backup_file>"
    exit 1
fi

BACKUP_FILE="$1"

if [ ! -f "$BACKUP_FILE" ]; then
    echo "备份文件不存在: $BACKUP_FILE"
    exit 1
fi

echo "从备份恢复: $BACKUP_FILE"

# 停止相关服务（如果存在）
systemctl stop sysml-validator 2>/dev/null || true

# 创建备份当前状态
echo "备份当前状态..."
cp sysml-v2-validator-1.0.0.jar sysml-v2-validator-1.0.0.jar.restore_backup 2>/dev/null || true

# 恢复文件
echo "恢复文件..."
tar -xzf "$BACKUP_FILE"

# 验证恢复
if java -jar sysml-v2-validator-1.0.0.jar --version &> /dev/null; then
    echo "✅ 恢复成功"

    # 重启服务
    systemctl start sysml-validator 2>/dev/null || true
else
    echo "❌ 恢复失败，回滚"
    mv sysml-v2-validator-1.0.0.jar.restore_backup sysml-v2-validator-1.0.0.jar
    exit 1
fi
```

---

这份详细的安装配置和部署指南涵盖了SysML v2验证器的各种部署场景和维护需求，为用户提供了完整的部署和运维解决方案。