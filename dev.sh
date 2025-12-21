#!/bin/bash

echo "========================================="
echo "蔓莎公主摄影项目管理脚本"
echo "========================================="
echo "项目路径: $(pwd)"
echo "用户: $(whoami)"
echo "时间: $(date)"
echo ""

# 设置错误时退出
set -e

# 检查是否在正确的目录
if [[ ! -f "docker-compose.yml" ]]; then
    echo "❌ 错误: 请在项目根目录执行此脚本"
    echo "正确路径: /mnt/d/work/code/photographyMall/photographyMall"
    exit 1
fi

# 显示菜单
show_menu() {
    echo "请选择操作:"
    echo "1) 🚀 开发环境启动 (推荐)"
    echo "2) 📦 生产环境部署"
    echo "3) 🔧 仅构建项目"
    echo "4) 🧪 测试API接口"
    echo "5) 📊 查看服务状态"
    echo "6) 🛑 停止所有服务"
    echo "7) 🔄 重启服务"
    echo "8) 📋 查看日志"
    echo "9) 🧹 清理环境"
    echo "0) ❌ 退出"
    echo ""
}

# 开发环境启动
start_dev() {
    echo ""
    echo "🚀 启动开发环境..."
    
    # 启动MySQL
    echo "📦 启动MySQL数据库..."
    docker compose up -d mysql
    
    echo "⏳ 等待MySQL启动..."
    sleep 15
    
    # 构建后端
    echo "🔨 构建后端服务..."
    cd backend
    mvn clean package -DskipTests -q
    cd ..
    
    # 启动后端服务（后台运行）
    echo "☕ 启动后端服务..."
    cd backend
    nohup java -jar target/photography-shop-1.0.0.jar > ../logs/backend.log 2>&1 &
    BACKEND_PID=$!
    echo $BACKEND_PID > ../logs/backend.pid
    cd ..
    
    echo "⏳ 等待后端服务启动..."
    sleep 10
    
    # 启动前端开发服务器
    echo "🎨 启动前端开发服务器..."
    cd admin
    echo ""
    echo "========================================="
    echo "开发环境启动完成！"
    echo "========================================="
    echo ""
    echo "📍 访问地址:"
    echo "   前端开发: http://localhost:3000"
    echo "   后端API:  http://localhost:8080/api/v1"
    echo "   管理后台: http://localhost:3000 (开发模式)"
    echo ""
    echo "🔑 默认账号:"
    echo "   用户名: admin"
    echo "   密码: admin123"
    echo ""
    echo "📋 服务状态:"
    echo "   MySQL: 运行中 (端口3306)"
    echo "   后端:  运行中 (端口8080)"
    echo "   前端:  启动中 (端口3000)"
    echo ""
    echo "按 Ctrl+C 停止前端开发服务器"
    echo "后端服务将继续在后台运行"
    echo ""
    npm run dev
}

# 生产环境部署
deploy_prod() {
    echo ""
    echo "📦 生产环境部署..."
    
    # 构建前端
    echo "🎨 构建前端..."
    cd admin
    npm run build
    cd ..
    
    # 构建后端
    echo "☕ 构建后端..."
    cd backend
    mvn clean package -DskipTests -q
    cd ..
    
    # 启动所有容器
    echo "🐳 启动Docker容器..."
    docker compose up -d
    
    echo "⏳ 等待服务启动..."
    sleep 20
    
    # 检查服务状态
    check_status
}

# 仅构建
build_only() {
    echo ""
    echo "🔨 构建项目..."
    
    # 构建前端
    echo "🎨 构建前端..."
    cd admin
    npm run build
    cd ..
    
    # 构建后端
    echo "☕ 构建后端..."
    cd backend
    mvn clean package -DskipTests
    cd ..
    
    echo "✅ 构建完成"
}

# 测试API
test_api() {
    echo ""
    echo "🧪 测试API接口..."
    
    # 测试API根路径
    echo "测试API根路径..."
    if curl -s http://localhost:8080/api/v1 > /dev/null; then
        echo "✅ API根路径正常"
        curl -s http://localhost:8080/api/v1 | head -c 200
        echo ""
    else
        echo "❌ API根路径异常"
    fi
    
    # 测试登录接口
    echo ""
    echo "测试登录接口..."
    login_response=$(curl -s -X POST http://localhost:8080/api/v1/auth/admin/login \
      -H "Content-Type: application/json" \
      -d '{"username":"admin","password":"admin123"}' \
      -w "%{http_code}")
    
    status_code="${login_response: -3}"
    response_body="${login_response%???}"
    
    if [ "$status_code" = "200" ]; then
        echo "✅ 登录接口正常 (HTTP $status_code)"
        if echo "$response_body" | grep -q '"success":true'; then
            echo "✅ 登录验证成功"
        else
            echo "❌ 登录验证失败"
        fi
        echo "响应: $(echo "$response_body" | head -c 200)..."
    else
        echo "❌ 登录接口异常 (HTTP $status_code)"
        echo "响应: $response_body"
    fi
    echo ""
}

# 检查服务状态
check_status() {
    echo ""
    echo "📊 服务状态:"
    echo ""
    
    # Docker容器状态
    echo "🐳 Docker容器:"
    docker compose ps
    echo ""
    
    # 端口占用情况
    echo "🔌 端口占用:"
    echo "MySQL (3306): $(netstat -tulpn 2>/dev/null | grep :3306 | wc -l) 个连接"
    echo "后端 (8080): $(netstat -tulpn 2>/dev/null | grep :8080 | wc -l) 个连接"
    echo "前端 (3000): $(netstat -tulpn 2>/dev/null | grep :3000 | wc -l) 个连接"
    echo ""
    
    # 测试连接
    echo "🔗 连接测试:"
    if curl -s http://localhost:8080/api/v1 > /dev/null; then
        echo "✅ 后端服务正常"
    else
        echo "❌ 后端服务异常"
    fi
    
    if curl -s http://localhost:3000 > /dev/null; then
        echo "✅ 前端服务正常"
    else
        echo "⚠️  前端服务未启动（开发模式需手动启动）"
    fi
}

# 停止服务
stop_services() {
    echo ""
    echo "🛑 停止所有服务..."
    
    # 停止Docker容器
    docker compose down
    
    # 停止后端进程
    if [[ -f "logs/backend.pid" ]]; then
        BACKEND_PID=$(cat logs/backend.pid)
        if kill -0 $BACKEND_PID 2>/dev/null; then
            kill $BACKEND_PID
            echo "✅ 后端服务已停止"
        fi
        rm -f logs/backend.pid
    fi
    
    # 停止可能的前端进程
    pkill -f "vite" 2>/dev/null || true
    
    echo "✅ 所有服务已停止"
}

# 重启服务
restart_services() {
    echo ""
    echo "🔄 重启服务..."
    stop_services
    sleep 3
    deploy_prod
}

# 查看日志
view_logs() {
    echo ""
    echo "📋 选择要查看的日志:"
    echo "1) Docker容器日志"
    echo "2) 后端应用日志"
    echo "3) 实时日志"
    echo ""
    read -p "请选择 (1-3): " log_choice
    
    case $log_choice in
        1)
            docker compose logs --tail=100
            ;;
        2)
            if [[ -f "logs/backend.log" ]]; then
                tail -100 logs/backend.log
            else
                echo "❌ 后端日志文件不存在"
            fi
            ;;
        3)
            echo "实时查看日志 (按Ctrl+C退出):"
            docker compose logs -f --tail=50
            ;;
        *)
            echo "❌ 无效选择"
            ;;
    esac
}

# 清理环境
clean_env() {
    echo ""
    echo "🧹 清理环境..."
    
    # 停止服务
    stop_services
    
    # 清理Docker
    echo "🐳 清理Docker资源..."
    docker compose down -v
    docker system prune -f
    
    # 清理构建文件
    echo "🗑️  清理构建文件..."
    rm -rf backend/target
    rm -rf admin/dist
    rm -rf admin/node_modules/.vite
    rm -rf logs/*.log
    rm -f logs/*.pid
    
    echo "✅ 环境清理完成"
}

# 创建必要目录
mkdir -p logs

# 主循环
while true; do
    show_menu
    read -p "请选择操作 (0-9): " choice
    
    case $choice in
        1)
            start_dev
            ;;
        2)
            deploy_prod
            ;;
        3)
            build_only
            ;;
        4)
            test_api
            ;;
        5)
            check_status
            ;;
        6)
            stop_services
            ;;
        7)
            restart_services
            ;;
        8)
            view_logs
            ;;
        9)
            clean_env
            ;;
        0)
            echo "👋 再见！"
            exit 0
            ;;
        *)
            echo "❌ 无效选择，请重新输入"
            ;;
    esac
    
    echo ""
    read -p "按Enter键继续..."
    echo ""
done