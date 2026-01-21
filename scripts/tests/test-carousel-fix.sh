#!/bin/bash

# 轮播图修复验证脚本
# 测试轮播图显示问题的修复效果

echo "=== 蔓莎公主摄影小程序 - 轮播图修复验证 ==="
echo "测试时间: $(date '+%Y-%m-%d %H:%M:%S')"
echo ""

# 1. 检查后端服务状态
echo "1. 检查后端服务状态..."
if curl -s http://localhost:8080/actuator/health > /dev/null; then
    echo "✅ 后端服务运行正常"
else
    echo "❌ 后端服务未运行，请先启动后端服务"
    echo "启动命令: cd backend && mvn spring-boot:run"
    exit 1
fi

echo ""

# 2. 测试店铺信息API
echo "2. 测试店铺信息API..."
SHOP_RESPONSE=$(curl -s http://localhost:8080/api/v1/shop/info)
echo "店铺信息响应: $SHOP_RESPONSE"

# 提取图片URL
IMAGE_URLS=$(echo "$SHOP_RESPONSE" | grep -o 'http://localhost:8080/api/v1/files/[0-9]*/view' | head -5)

if [ -z "$IMAGE_URLS" ]; then
    echo "❌ 未找到图片URL"
else
    echo "✅ 找到图片URL:"
    echo "$IMAGE_URLS"
fi

echo ""

# 3. 测试图片端点
echo "3. 测试图片端点..."
for url in $IMAGE_URLS; do
    echo "测试图片: $url"
    
    # 获取HTTP状态码和内容长度
    RESPONSE=$(curl -s -I "$url")
    STATUS=$(echo "$RESPONSE" | grep "HTTP" | awk '{print $2}')
    CONTENT_LENGTH=$(echo "$RESPONSE" | grep -i "content-length" | awk '{print $2}' | tr -d '\r')
    CONTENT_TYPE=$(echo "$RESPONSE" | grep -i "content-type" | awk '{print $2}' | tr -d '\r')
    
    echo "  状态码: $STATUS"
    echo "  内容长度: $CONTENT_LENGTH bytes"
    echo "  内容类型: $CONTENT_TYPE"
    
    if [ "$STATUS" = "200" ]; then
        if [ "$CONTENT_LENGTH" = "70" ]; then
            echo "  ⚠️  返回占位符图片（实际图片文件不存在）"
        else
            echo "  ✅ 返回实际图片文件"
        fi
    else
        echo "  ❌ 图片请求失败"
    fi
    echo ""
done

# 4. 检查上传目录
echo "4. 检查上传目录..."
if [ -d "/app/uploads" ]; then
    echo "✅ 上传目录存在: /app/uploads"
    echo "目录内容:"
    ls -la /app/uploads/ 2>/dev/null || echo "目录为空或无权限访问"
elif [ -d "uploads" ]; then
    echo "✅ 本地上传目录存在: ./uploads"
    echo "目录内容:"
    ls -la uploads/ 2>/dev/null || echo "目录为空"
else
    echo "❌ 上传目录不存在"
    echo "创建上传目录..."
    mkdir -p uploads
    echo "✅ 已创建本地上传目录: ./uploads"
fi

echo ""

# 5. 检查数据库中的图片记录
echo "5. 检查数据库图片记录..."
echo "注意: 需要手动检查数据库中 image_resources 表的记录"
echo "SQL查询: SELECT id, relative_path, mime_type FROM image_resources WHERE category = 'BANNER';"

echo ""

# 6. 小程序开发工具网络配置检查
echo "6. 小程序开发工具配置建议..."
echo "请确保小程序开发工具中的网络配置："
echo "- 不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书"
echo "- 开启调试模式"
echo "- 允许 HTTP 请求"

echo ""

# 7. 轮播图修复总结
echo "7. 轮播图修复总结..."
echo "已完成的修复："
echo "✅ 更新轮播图XHSML模板，添加错误处理和状态管理"
echo "✅ 完善JavaScript逻辑，增加图片加载事件处理"
echo "✅ 优化CSS样式，简化设计令牌使用"
echo "✅ 添加占位符图片机制"
echo "✅ 增强用户交互体验（点击预览、指示器点击）"

echo ""
echo "如果轮播图仍然不显示，可能的原因："
echo "1. 实际图片文件不存在（返回占位符）"
echo "2. 小程序开发工具网络限制"
echo "3. 数据库中缺少轮播图数据"
echo "4. 文件路径配置问题"

echo ""
echo "=== 测试完成 ==="