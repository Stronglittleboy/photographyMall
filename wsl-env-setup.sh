#!/bin/bash

# WSL环境配置脚本 - 共享Windows主机Scoop环境

echo "配置WSL环境以共享Windows主机的JDK和Maven..."

# 备份原始.bashrc
cp ~/.bashrc ~/.bashrc.backup.$(date +%Y%m%d_%H%M%S)

# 添加环境变量到.bashrc
cat >> ~/.bashrc << 'EOF'

# ========== Windows Scoop环境共享配置 ==========
# JDK环境变量
export JAVA_HOME="/mnt/c/Users/Administrator/scoop/apps/openjdk17/current"
export PATH="$JAVA_HOME/bin:$PATH"

# Maven环境变量  
export MAVEN_HOME="/mnt/c/Users/Administrator/scoop/apps/maven/current"
export PATH="$MAVEN_HOME/bin:$PATH"

# Scoop shims路径
export PATH="/mnt/c/Users/Administrator/scoop/shims:$PATH"

# 项目环境变量
export PROJECT_ROOT="/mnt/d/work/code/photographyMall/photographyMall"

# 别名配置
alias java='java.exe'
alias javac='javac.exe'
alias mvn='mvn.cmd'

echo "WSL环境已配置完成 - JDK和Maven可用"
EOF

echo "环境配置已添加到 ~/.bashrc"
echo "请运行以下命令重新加载配置："
echo "source ~/.bashrc"