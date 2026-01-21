#!/bin/bash
# 蔓莎公主摄影小程序快速启动脚本

echo "🚀 启动蔓莎公主摄影小程序..."

# 1. 检查MySQL服务
echo "📦 检查MySQL服务..."
if docker ps | grep -q mysql; then
    echo "✅ MySQL容器已运行"
elif systemctl is-active --quiet mysql; then
    echo "✅ 本地MySQL服务已运行"
else
    echo "⚠️  尝试启动MySQL容器..."
    docker compose up -d mysql
    if [ $? -ne 0 ]; then
        echo "❌ MySQL容器启动失败，尝试启动本地MySQL..."
        sudo systemctl start mysql
    fi
fi

# 等待MySQL启动
echo "⏳ 等待MySQL启动完成..."
sleep 5

# 2. 启动后端服务
echo "☕ 启动Java后端服务..."
cd backend
mvn spring-boot:run &
BACKEND_PID=$!
cd ..

# 3. 启动前端服务
echo "🎨 启动Vue前端服务..."
cd admin
npm run dev &
FRONTEND_PID=$!
cd ..

echo "✅ 服务启动完成！"
echo "📍 前端地址: http://localhost:3000"
echo "📍 后端地址: http://localhost:8080"
echo "📍 管理后台: http://localhost:3000/admin"

echo ""
echo "🔧 服务进程ID:"
echo "   后端PID: $BACKEND_PID"
echo "   前端PID: $FRONTEND_PID"

echo ""
echo "⚠️  停止服务请运行: pkill -f 'spring-boot:run' && pkill -f 'npm run dev'"