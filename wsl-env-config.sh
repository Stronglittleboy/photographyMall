#!/bin/bash

# WSL环境配置脚本 - 改进版

echo "配置WSL环境以共享Windows主机的JDK和Maven..."

# 创建本地bin目录
mkdir -p ~/bin

# 创建Java包装脚本
cat > ~/bin/java << 'EOF'
#!/bin/bash
exec /mnt/c/Users/Administrator/scoop/apps/openjdk17/current/bin/java.exe "$@"
EOF

cat > ~/bin/javac << 'EOF'
#!/bin/bash
exec /mnt/c/Users/Administrator/scoop/apps/openjdk17/current/bin/javac.exe "$@"
EOF

# 创建Maven包装脚本
cat > ~/bin/mvn << 'EOF'
#!/bin/bash
export JAVA_HOME="/mnt/c/Users/Administrator/scoop/apps/openjdk17/current"
exec cmd.exe /c "C:\Users\Administrator\scoop\apps\maven\current\bin\mvn.cmd" "$@"
EOF

# 设置执行权限
chmod +x ~/bin/java ~/bin/javac ~/bin/mvn

# 备份并更新.bashrc
cp ~/.bashrc ~/.bashrc.backup.$(date +%Y%m%d_%H%M%S)

# 添加环境变量
cat >> ~/.bashrc << 'EOF'

# ========== WSL Java/Maven 环境配置 ==========
export JAVA_HOME="/mnt/c/Users/Administrator/scoop/apps/openjdk17/current"
export MAVEN_HOME="/mnt/c/Users/Administrator/scoop/apps/maven/current"
export PATH="$HOME/bin:$PATH"
export PROJECT_ROOT="/mnt/d/work/code/photographyMall/photographyMall"

echo "WSL环境已配置 - Java $(java -version 2>&1 | head -1 | cut -d'"' -f2) 和 Maven 可用"
EOF

echo "环境配置完成！"
echo "请运行: source ~/.bashrc"