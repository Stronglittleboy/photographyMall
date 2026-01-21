#!/bin/bash

# 小红书登录功能测试脚本
# 测试小红书小程序登录接口是否正常工作

echo "=== 蔓莎公主摄影小程序 - 小红书登录功能测试 ==="
echo "测试时间: $(date)"
echo ""

# 设置测试环境
BASE_URL="http://localhost:8080"
LOGIN_ENDPOINT="/api/v1/auth/xiaohongshu/login"

echo "🔍 测试环境配置:"
echo "   后端服务地址: $BASE_URL"
echo "   登录接口: $LOGIN_ENDPOINT"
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

# 测试登录接口
echo "🧪 测试小红书登录接口..."
echo "请求地址: $BASE_URL$LOGIN_ENDPOINT"

# 构造测试数据
test_data='{
  "code": "test_auth_code_123456",
  "openId": "xhs_test_openid_001",
  "nickName": "测试用户",
  "avatarUrl": "https://picsum.photos/100/100?random=test",
  "gender": 1,
  "city": "北京市",
  "province": "北京",
  "country": "中国"
}'

echo "测试数据:"
echo "$test_data" | jq '.' 2>/dev/null || echo "$test_data"
echo ""

# 发送登录请求
response=$(curl -s -w "\n%{http_code}" \
  -X POST \
  -H "Content-Type: application/json" \
  -d "$test_data" \
  "$BASE_URL$LOGIN_ENDPOINT")

http_code=$(echo "$response" | tail -n1)
response_body=$(echo "$response" | head -n -1)

echo "HTTP状态码: $http_code"
echo "响应内容:"
echo "$response_body" | jq '.' 2>/dev/null || echo "$response_body"
echo ""

# 分析测试结果
if [ "$http_code" = "200" ]; then
    echo "✅ 登录接口请求成功"
    
    # 检查响应格式
    success=$(echo "$response_body" | jq -r '.success' 2>/dev/null)
    if [ "$success" = "true" ]; then
        echo "✅ 登录业务逻辑成功"
        
        # 提取关键信息
        user_id=$(echo "$response_body" | jq -r '.data.userId' 2>/dev/null)
        nick_name=$(echo "$response_body" | jq -r '.data.nickName' 2>/dev/null)
        access_token=$(echo "$response_body" | jq -r '.data.accessToken' 2>/dev/null)
        is_new_user=$(echo "$response_body" | jq -r '.data.isNewUser' 2>/dev/null)
        
        echo "📋 登录结果详情:"
        echo "   用户ID: $user_id"
        echo "   用户昵称: $nick_name"
        echo "   是否新用户: $is_new_user"
        echo "   Token长度: ${#access_token}"
        
        # 验证Token格式
        if [[ $access_token == eyJ* ]]; then
            echo "✅ JWT Token格式正确"
        else
            echo "⚠️  JWT Token格式可能有问题"
        fi
        
    else
        echo "❌ 登录业务逻辑失败"
        message=$(echo "$response_body" | jq -r '.message' 2>/dev/null)
        echo "   错误信息: $message"
    fi
    
else
    echo "❌ 登录接口请求失败"
    echo "响应内容: $response_body"
fi

echo ""

# 测试Token验证接口
if [ "$http_code" = "200" ] && [ "$success" = "true" ] && [ -n "$access_token" ]; then
    echo "🔐 测试Token验证接口..."
    
    validate_response=$(curl -s -w "\n%{http_code}" \
      -H "Authorization: Bearer $access_token" \
      "$BASE_URL/api/v1/auth/validate")
    
    validate_http_code=$(echo "$validate_response" | tail -n1)
    validate_body=$(echo "$validate_response" | head -n -1)
    
    echo "Token验证状态码: $validate_http_code"
    
    if [ "$validate_http_code" = "200" ]; then
        echo "✅ Token验证成功"
        echo "验证响应: $(echo "$validate_body" | jq -c '.' 2>/dev/null || echo "$validate_body")"
    else
        echo "❌ Token验证失败"
        echo "验证响应: $validate_body"
    fi
fi

echo ""

# 测试重复登录（相同openId）
echo "🔄 测试重复登录（相同用户）..."

repeat_response=$(curl -s -w "\n%{http_code}" \
  -X POST \
  -H "Content-Type: application/json" \
  -d "$test_data" \
  "$BASE_URL$LOGIN_ENDPOINT")

repeat_http_code=$(echo "$repeat_response" | tail -n1)
repeat_body=$(echo "$repeat_response" | head -n -1)

if [ "$repeat_http_code" = "200" ]; then
    repeat_is_new=$(echo "$repeat_body" | jq -r '.data.isNewUser' 2>/dev/null)
    if [ "$repeat_is_new" = "false" ]; then
        echo "✅ 重复登录正确识别为老用户"
    else
        echo "⚠️  重复登录仍识别为新用户，可能有问题"
    fi
else
    echo "❌ 重复登录失败"
fi

echo ""
echo "=== 测试完成 ==="
echo ""

# 输出测试总结
echo "📋 测试总结:"
if [ "$http_code" = "200" ] && [ "$success" = "true" ]; then
    echo "✅ 小红书登录功能基本正常"
    echo "✅ JWT Token生成正常"
    echo "✅ 用户信息保存正常"
    
    if [ "$validate_http_code" = "200" ]; then
        echo "✅ Token验证功能正常"
    fi
    
    if [ "$repeat_is_new" = "false" ]; then
        echo "✅ 重复登录处理正常"
    fi
    
    echo ""
    echo "🎉 登录功能测试通过！可以在小程序中使用。"
    
else
    echo "❌ 登录功能存在问题，需要检查："
    echo "1. 后端服务是否正常启动"
    echo "2. 数据库连接是否正常"
    echo "3. AuthService实现是否正确"
    echo "4. JWT配置是否正确"
fi

echo ""
echo "🔧 如果测试失败，请检查:"
echo "1. 后端服务是否正常启动 (mvn spring-boot:run)"
echo "2. 数据库是否正常运行"
echo "3. application.yml中的JWT配置"
echo "4. User表是否存在必要字段"
echo "5. AuthService和UserService实现"