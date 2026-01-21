#!/bin/bash

echo "========================================="
echo "配置Docker无需sudo权限"
echo "========================================="

# 检查Docker是否已安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker未安装，请先安装Docker"
    exit 1
fi

# 创建docker用户组（如果不存在）
if ! getent group docker > /dev/null 2>&1; then
    echo "📦 创建docker用户组..."
    sudo groupadd docker
fi

# 将当前用户添加到docker组
echo "👤 将用户 $(whoami) 添加到docker组..."
sudo usermod -aG docker $USER

# 启动Docker服务
echo "🚀 启动Docker服务..."
sudo systemctl enable docker
sudo systemctl start docker

echo ""
echo "✅ Docker配置完成！"
echo ""
echo "⚠️  重要提醒："
echo "   1. 请重新登录或重启WSL以使组权限生效"
echo "   2. 重新登录后运行: newgrp docker"
echo "   3. 测试命令: docker run hello-world"
echo ""
echo "🔄 重新登录WSL命令:"
echo "   exit"
echo "   wsl -u hlw"
echo ""