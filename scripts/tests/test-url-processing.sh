#!/bin/bash

# URL处理功能测试脚本
# 测试后端统一URL处理是否正常工作

echo "=== 蔓莎公主摄影小程序 - URL处理功能测试 ==="
echo "测试时间: $(date)"
echo ""

# 设置测试环境
BASE_URL="http://localhost:8080"
API_ENDPOINT="/api/v1/shop/info"

echo "🔍 测试环境配置:"
echo "   后端服务地址: $BASE_URL"
echo "   测试接口: $API_ENDPOINT"
echo ""

# 检查后端服务是否启动
echo "📡 检查后端服务状态..."
if curl -s --connect-timeout 5 "$BASE_URL/actuator/health" > /dev/null; then
    echo "✅ 后端服务正常运行"
else
    echo "❌ 后端服务未启动，请先启动后端服务"
    echo "   启动命令: cd backend && mvn spring-boot:run"
    exit 1
fi

echo ""

# 测试店铺信息接口
echo "🧪 测试店铺信息接口URL处理..."
echo "请求地址: $BASE_URL$API_ENDPOINT"

response=$(curl -s -w "\n%{http_code}" "$BASE_URL$API_ENDPOINT")
http_code=$(echo "$response" | tail -n1)
response_body=$(echo "$response" | head -n -1)

echo "HTTP状态码: $http_code"

if [ "$http_code" = "200" ]; then
    echo "✅ 接口请求成功"
    
    # 检查响应中的images字段是否包含完整URL
    echo ""
    echo "🔍 检查图片URL处理结果:"
    
    # 提取images字段
    images=$(echo "$response_body" | grep -o '"images":\[[^]]*\]' | head -1)
    
    if [ -n "$images" ]; then
        echo "找到images字段: $images"
        
        # 检查是否包含完整URL
        if echo "$images" | grep -q "http://localhost:8080"; then
            echo "✅ 图片URL已正确处理为完整URL"
            echo "   示例URL: $(echo "$images" | grep -o 'http://localhost:8080[^"]*' | head -1)"
        else
            echo "⚠️  图片URL可能仍为相对路径"
            echo "   请检查UrlUtil是否正确注入到ShopController"
        fi
    else
        echo "⚠️  未找到images字段，可能是默认数据问题"
    fi
    
else
    echo "❌ 接口请求失败"
    echo "响应内容: $response_body"
fi

echo ""

# 测试占位符图片接口
echo "🖼️  测试占位符图片接口..."
placeholder_url="$BASE_URL/api/v1/files/placeholder/view"
echo "请求地址: $placeholder_url"

placeholder_response=$(curl -s -w "%{http_code}" -o /dev/null "$placeholder_url")

if [ "$placeholder_response" = "200" ]; then
    echo "✅ 占位符图片接口正常"
else
    echo "❌ 占位符图片接口异常，状态码: $placeholder_response"
fi

echo ""

# 测试文件查看接口
echo "📁 测试文件查看接口..."
file_view_url="$BASE_URL/api/v1/files/1/view"
echo "请求地址: $file_view_url"

file_response=$(curl -s -w "%{http_code}" -o /dev/null "$file_view_url")

if [ "$file_response" = "200" ]; then
    echo "✅ 文件查看接口正常"
elif [ "$file_response" = "404" ]; then
    echo "⚠️  文件不存在（正常，返回占位符）"
else
    echo "❌ 文件查看接口异常，状态码: $file_response"
fi

echo ""
echo "=== 测试完成 ==="
echo ""

# 输出使用建议
echo "📋 使用建议:"
echo "1. 前端（admin和小程序）现在可以直接使用后端返回的完整URL"
echo "2. 无需在前端进行URL拼接处理"
echo "3. 环境切换时只需修改后端配置文件中的app.file.base-url"
echo "4. 开发环境: http://localhost:8080"
echo "5. 生产环境: https://wangliang.dns.army:16671"
echo ""

echo "🔧 如果测试失败，请检查:"
echo "1. 后端服务是否正常启动"
echo "2. UrlUtil类是否正确创建并注入"
echo "3. ShopController是否正确使用UrlUtil"
echo "4. application.yml中的app.file.base-url配置是否正确"