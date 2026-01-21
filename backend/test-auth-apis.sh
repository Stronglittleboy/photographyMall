#!/bin/bash

# 蔓莎公主摄影小程序认证API测试脚本
# 测试小红书登录集成和JWT Token认证机制

echo "=== 蔓莎公主摄影小程序认证API测试 ==="
echo "测试时间: $(date)"
echo ""

# 设置API基础URL
BASE_URL="http://localhost:8080/api/v1"

# 颜色输出函数
print_success() {
    echo -e "\033[32m✓ $1\033[0m"
}

print_error() {
    echo -e "\033[31m✗ $1\033[0m"
}

print_info() {
    echo -e "\033[34mℹ $1\033[0m"
}

# 测试API响应
test_api() {
    local method=$1
    local url=$2
    local data=$3
    local description=$4
    local expected_status=${5:-200}
    
    echo "测试: $description"
    echo "请求: $method $url"
    
    if [ -n "$data" ]; then
        echo "数据: $data"
        response=$(curl -s -w "\n%{http_code}" -X $method \
            -H "Content-Type: application/json" \
            -d "$data" \
            "$BASE_URL$url")
    else
        response=$(curl -s -w "\n%{http_code}" -X $method \
            -H "Content-Type: application/json" \
            "$BASE_URL$url")
    fi
    
    # 分离响应体和状态码
    body=$(echo "$response" | head -n -1)
    status_code=$(echo "$response" | tail -n 1)
    
    echo "状态码: $status_code"
    echo "响应: $body"
    
    if [ "$status_code" -eq "$expected_status" ]; then
        print_success "测试通过"
    else
        print_error "测试失败 - 期望状态码: $expected_status, 实际: $status_code"
    fi
    
    echo "----------------------------------------"
    return $status_code
}

# 检查服务器是否运行
echo "检查服务器状态..."
if ! curl -s "$BASE_URL/../actuator/health" > /dev/null; then
    print_error "服务器未运行，请先启动后端服务"
    echo "启动命令: mvn spring-boot:run"
    exit 1
fi
print_success "服务器运行正常"
echo ""

# 1. 测试小红书登录 - 新用户注册
echo "=== 1. 小红书登录测试 - 新用户注册 ==="
login_data='{
    "openId": "test-openid-' $(date +%s) '",
    "nickName": "测试用户",
    "avatarUrl": "https://example.com/avatar.jpg",
    "phone": "13800138000",
    "authCode": "test-auth-code"
}'

test_api "POST" "/auth/xiaohongshu/login" "$login_data" "小红书登录 - 新用户注册"

# 保存登录响应以获取Token
login_response=$(curl -s -X POST \
    -H "Content-Type: application/json" \
    -d "$login_data" \
    "$BASE_URL/auth/xiaohongshu/login")

# 提取Token（使用jq如果可用，否则使用简单的文本处理）
if command -v jq > /dev/null; then
    access_token=$(echo "$login_response" | jq -r '.data.accessToken // empty')
    refresh_token=$(echo "$login_response" | jq -r '.data.refreshToken // empty')
else
    # 简单的文本提取（不够健壮，但在没有jq的情况下可用）
    access_token=$(echo "$login_response" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
    refresh_token=$(echo "$login_response" | grep -o '"refreshToken":"[^"]*"' | cut -d'"' -f4)
fi

echo ""

# 2. 测试小红书登录 - 现有用户登录
echo "=== 2. 小红书登录测试 - 现有用户登录 ==="
test_api "POST" "/auth/xiaohongshu/login" "$login_data" "小红书登录 - 现有用户登录"
echo ""

# 3. 测试Token验证
echo "=== 3. Token验证测试 ==="
if [ -n "$access_token" ] && [ "$access_token" != "null" ]; then
    print_info "使用Access Token: ${access_token:0:20}..."
    
    # 测试Token验证接口
    validate_response=$(curl -s -w "\n%{http_code}" -X GET \
        -H "Authorization: Bearer $access_token" \
        "$BASE_URL/auth/validate")
    
    validate_body=$(echo "$validate_response" | head -n -1)
    validate_status=$(echo "$validate_response" | tail -n 1)
    
    echo "Token验证响应: $validate_body"
    echo "状态码: $validate_status"
    
    if [ "$validate_status" -eq "200" ]; then
        print_success "Token验证通过"
    else
        print_error "Token验证失败"
    fi
else
    print_error "未获取到有效的Access Token，跳过Token验证测试"
fi
echo ""

# 4. 测试获取当前用户信息
echo "=== 4. 获取当前用户信息测试 ==="
if [ -n "$access_token" ] && [ "$access_token" != "null" ]; then
    me_response=$(curl -s -w "\n%{http_code}" -X GET \
        -H "Authorization: Bearer $access_token" \
        "$BASE_URL/auth/me")
    
    me_body=$(echo "$me_response" | head -n -1)
    me_status=$(echo "$me_response" | tail -n 1)
    
    echo "用户信息响应: $me_body"
    echo "状态码: $me_status"
    
    if [ "$me_status" -eq "200" ]; then
        print_success "获取用户信息成功"
    else
        print_error "获取用户信息失败"
    fi
else
    print_error "未获取到有效的Access Token，跳过用户信息测试"
fi
echo ""

# 5. 测试Token刷新
echo "=== 5. Token刷新测试 ==="
if [ -n "$refresh_token" ] && [ "$refresh_token" != "null" ]; then
    print_info "使用Refresh Token: ${refresh_token:0:20}..."
    
    refresh_data="{\"refreshToken\": \"$refresh_token\"}"
    test_api "POST" "/auth/refresh" "$refresh_data" "Token刷新"
else
    print_error "未获取到有效的Refresh Token，跳过Token刷新测试"
fi
echo ""

# 6. 测试用户登出
echo "=== 6. 用户登出测试 ==="
if [ -n "$access_token" ] && [ "$access_token" != "null" ]; then
    logout_response=$(curl -s -w "\n%{http_code}" -X POST \
        -H "Authorization: Bearer $access_token" \
        "$BASE_URL/auth/logout")
    
    logout_body=$(echo "$logout_response" | head -n -1)
    logout_status=$(echo "$logout_response" | tail -n 1)
    
    echo "登出响应: $logout_body"
    echo "状态码: $logout_status"
    
    if [ "$logout_status" -eq "200" ]; then
        print_success "用户登出成功"
    else
        print_error "用户登出失败"
    fi
else
    print_error "未获取到有效的Access Token，跳过登出测试"
fi
echo ""

# 7. 测试无效Token场景
echo "=== 7. 无效Token测试 ==="
invalid_token="invalid-token-12345"
invalid_response=$(curl -s -w "\n%{http_code}" -X GET \
    -H "Authorization: Bearer $invalid_token" \
    "$BASE_URL/auth/validate")

invalid_body=$(echo "$invalid_response" | head -n -1)
invalid_status=$(echo "$invalid_response" | tail -n 1)

echo "无效Token验证响应: $invalid_body"
echo "状态码: $invalid_status"

if [ "$invalid_status" -eq "401" ]; then
    print_success "无效Token正确返回401状态码"
else
    print_error "无效Token测试失败 - 期望401，实际: $invalid_status"
fi
echo ""

# 8. 测试缺少Token场景
echo "=== 8. 缺少Token测试 ==="
no_token_response=$(curl -s -w "\n%{http_code}" -X GET \
    "$BASE_URL/auth/validate")

no_token_body=$(echo "$no_token_response" | head -n -1)
no_token_status=$(echo "$no_token_response" | tail -n 1)

echo "缺少Token验证响应: $no_token_body"
echo "状态码: $no_token_status"

if [ "$no_token_status" -eq "401" ]; then
    print_success "缺少Token正确返回401状态码"
else
    print_error "缺少Token测试失败 - 期望401，实际: $no_token_status"
fi
echo ""

# 9. 测试无效登录数据
echo "=== 9. 无效登录数据测试 ==="
invalid_login_data='{
    "openId": "",
    "nickName": "测试用户"
}'

test_api "POST" "/auth/xiaohongshu/login" "$invalid_login_data" "无效登录数据（空OpenID）" 400
echo ""

# 10. 测试无效刷新Token
echo "=== 10. 无效刷新Token测试 ==="
invalid_refresh_data='{"refreshToken": "invalid-refresh-token"}'
test_api "POST" "/auth/refresh" "$invalid_refresh_data" "无效刷新Token" 401
echo ""

echo "=== 认证API测试完成 ==="
echo "测试完成时间: $(date)"
echo ""
echo "注意事项："
echo "1. 确保MySQL数据库正在运行"
echo "2. 确保后端服务已启动 (mvn spring-boot:run)"
echo "3. 检查application.yml中的JWT配置"
echo "4. 如有测试失败，请检查日志文件: logs/photography-shop.log"