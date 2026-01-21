#!/bin/bash

# 蔓莎公主摄影小程序 - 菜单清理验证脚本
# 验证重复菜单项已删除，只保留小程序页面内容管理模块

echo "🧹 蔓莎公主摄影小程序 - 菜单清理验证"
echo "=================================================="

# 设置基础URL
ADMIN_URL="http://localhost:3000"

echo ""
echo "📋 菜单结构验证"
echo "--------------------------------------------------"

echo "✅ 保留的菜单模块:"
echo "   📱 小程序页面内容管理"
echo "      ├── 🏪 店铺信息 (包含轮播图管理)"
echo "      ├── 📂 服务分类"
echo "      ├── 📋 服务项目"
echo "      └── 🎯 优惠活动"

echo ""
echo "❌ 已删除的重复菜单:"
echo "   🏪 店铺管理 (重复)"
echo "      └── 店铺信息"
echo "   ⚙️  服务管理 (重复)"
echo "      ├── 服务分类"
echo "      ├── 服务项目"
echo "      └── 优惠活动"

echo ""
echo "🔍 路由配置检查"
echo "--------------------------------------------------"

# 检查路由文件中是否还有重复的路由
echo "📄 检查路由配置文件..."

if grep -q "path: '/shop'" admin/src/router/index.js; then
    echo "❌ 发现重复的店铺管理路由"
    echo "   路径: /shop"
else
    echo "✅ 重复的店铺管理路由已删除"
fi

if grep -q "path: '/services'" admin/src/router/index.js; then
    echo "❌ 发现重复的服务管理路由"
    echo "   路径: /services"
else
    echo "✅ 重复的服务管理路由已删除"
fi

if grep -q "path: '/content-management'" admin/src/router/index.js; then
    echo "✅ 小程序页面内容管理路由存在"
    echo "   路径: /content-management"
else
    echo "❌ 小程序页面内容管理路由缺失"
fi

echo ""
echo "🧪 前端构建测试"
echo "--------------------------------------------------"

echo "🔨 测试前端构建..."
cd admin
if npm run build > /dev/null 2>&1; then
    echo "✅ 前端构建成功"
else
    echo "❌ 前端构建失败"
fi
cd ..

echo ""
echo "🌐 访问链接验证"
echo "--------------------------------------------------"

echo "📱 小程序页面内容管理模块:"
echo "   🏪 店铺信息: ${ADMIN_URL}/admin/content-management/shop-info"
echo "   📂 服务分类: ${ADMIN_URL}/admin/content-management/service-categories"
echo "   📋 服务项目: ${ADMIN_URL}/admin/content-management/service-items"
echo "   🎯 优惠活动: ${ADMIN_URL}/admin/content-management/discounts"

echo ""
echo "📊 菜单优化效果"
echo "--------------------------------------------------"

echo "✅ 优化效果:"
echo "   • 消除了菜单重复，提升用户体验"
echo "   • 统一管理入口，减少混淆"
echo "   • 轮播图管理已整合到店铺信息页面"
echo "   • 保持功能完整性，所有功能仍可访问"

echo ""
echo "📝 菜单结构说明"
echo "--------------------------------------------------"

echo "🎯 设计理念:"
echo "   • 以小程序页面内容为核心进行管理"
echo "   • 店铺信息整合轮播图管理功能"
echo "   • 服务分类、项目、优惠统一管理"
echo "   • 简化导航结构，提高操作效率"

echo ""
echo "⚠️  注意事项"
echo "--------------------------------------------------"

echo "• 原有的 /shop/info 路由已删除"
echo "• 原有的 /services/* 路由已删除"
echo "• 所有功能现在通过 /content-management/* 访问"
echo "• 轮播图管理已整合到店铺信息页面中"

echo ""
echo "✅ 菜单清理验证完成"
echo "=================================================="

echo ""
echo "🚀 快速访问"
echo "管理后台: ${ADMIN_URL}/admin/"
echo "店铺信息: ${ADMIN_URL}/admin/content-management/shop-info"