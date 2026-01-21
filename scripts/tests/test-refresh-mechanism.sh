#!/bin/bash

# 测试前端刷新机制脚本
# 用于验证路由切换和数据刷新是否正常工作

echo "🔍 测试前端刷新机制"
echo "===================="

# 检查前端项目是否存在
if [ ! -d "admin" ]; then
    echo "❌ 错误: admin目录不存在"
    exit 1
fi

cd admin

echo "📦 检查依赖..."
if [ ! -d "node_modules" ]; then
    echo "⚠️  node_modules不存在，正在安装依赖..."
    npm install
fi

echo "🔧 检查关键文件..."

# 检查刷新机制相关文件
files=(
    "src/utils/refreshBus.js"
    "src/composables/useDataRefresh.js"
    "src/composables/useRouteRefresh.js"
    "src/views/TestRefresh.vue"
)

for file in "${files[@]}"; do
    if [ -f "$file" ]; then
        echo "✅ $file 存在"
    else
        echo "❌ $file 不存在"
    fi
done

echo ""
echo "🧪 语法检查..."

# 检查JavaScript语法
echo "检查 refreshBus.js..."
node -c src/utils/refreshBus.js && echo "✅ refreshBus.js 语法正确" || echo "❌ refreshBus.js 语法错误"

echo "检查 useDataRefresh.js..."
node -c src/composables/useDataRefresh.js && echo "✅ useDataRefresh.js 语法正确" || echo "❌ useDataRefresh.js 语法错误"

echo "检查 useRouteRefresh.js..."
node -c src/composables/useRouteRefresh.js && echo "✅ useRouteRefresh.js 语法正确" || echo "❌ useRouteRefresh.js 语法错误"

echo ""
echo "🔍 检查Vue组件中的刷新机制使用..."

# 检查哪些组件使用了刷新机制
echo "使用 useDataRefresh 的组件:"
grep -r "useDataRefresh" src/views/ --include="*.vue" | cut -d: -f1 | sort | uniq

echo ""
echo "使用 refreshBus 的组件:"
grep -r "refreshBus" src/views/ --include="*.vue" | cut -d: -f1 | sort | uniq

echo ""
echo "🚀 启动开发服务器进行测试..."
echo "请在浏览器中访问以下页面测试刷新机制:"
echo "1. http://localhost:3000/admin/test-refresh - 刷新机制测试页面"
echo "2. 在不同菜单间切换，观察控制台日志"
echo "3. 执行增删改操作，观察页面是否自动刷新"

echo ""
echo "按 Ctrl+C 停止服务器"

# 启动开发服务器
npm run dev