#!/bin/bash

# 蔓莎公主摄影小程序后台服务启动脚本

echo "🚀 启动蔓莎公主摄影小程序后台服务..."

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker未安装，请先安装Docker"
    exit 1
fi

# 检查docker-compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "❌ docker-compose未安装，请先安装docker-compose"
    exit 1
fi

# 创建必要的目录
echo "📁 创建必要的目录..."
mkdir -p mysql-data
mkdir -p uploads
mkdir -p logs

# 设置环境变量
export DB_PASSWORD=${DB_PASSWORD:-123456}
export JWT_SECRET=${JWT_SECRET:-mySecretKey123456789012345678901234567890}

echo "🔧 环境变量设置完成"
echo "   - 数据库密码: ${DB_PASSWORD}"
echo "   - JWT密钥: ${JWT_SECRET:0:20}..."

# 启动服务
echo "🐳 启动Docker容器..."
docker-compose up -d

# 等待服务启动
echo "⏳ 等待服务启动..."
sleep 10

# 检查服务状态
echo "🔍 检查服务状态..."
docker-compose ps

echo ""
echo "✅ 服务启动完成！"
echo ""
echo "📋 服务信息:"
echo "   - 后台API: http://localhost:8080/api/v1"
echo "   - 数据库: localhost:3306"
echo "   - 数据库名: photography_shop"
echo "   - 用户名: root"
echo "   - 密码: ${DB_PASSWORD}"
echo ""
echo "🔗 API接口测试:"
echo "   curl http://localhost:8080/api/v1/shop/info"
echo ""
echo "📝 查看日志:"
echo "   docker-compose logs -f photography-api"
echo ""
echo "🛑 停止服务:"
echo "   docker-compose down"