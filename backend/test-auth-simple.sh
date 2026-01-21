#!/bin/bash

# 简单的认证API测试脚本
# 测试小红书登录集成和JWT Token认证机制

echo "=== 蔓莎公主摄影小程序认证API简单测试 ==="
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

# 检查服务器是否运行
echo "检查服务器状态..."
if curl -s "$BASE_URL/../actuator/health" > /dev/null 2>&1; then
    print_success "服务器运行正常"
else
    print_error "服务器未运行，请先启动后端服务"
    echo "启动命令: mvn spring-boot:run"
    exit 1
fi
echo ""

# 1. 测试小红书登录 - 新用户注册
echo "=== 1. 小红书登录测试 ==="
login_data='{
    "openId": "test-openid-'$(date +%s)'",
    "nickName": "测试用户",
    "avatarUrl": "https://example.com/avatar.jpg",
    "phone": "13800138000",
    "authCode": "test-auth-code"
}'

echo "发送登录请求..."
echo "数据: $login_data"

response=$(curl -s -w "\n%{http_code}" -X POST \
    -H "Content-Type: application/json" \
    -d "$login_data" \
    "$BASE_URL/auth/xiaohongshu/login")

# 分离响应体和状态码
body=$(echo "$response" | head -n -1)
status_code=$(echo "$response" | tail -n 1)

echo "状态码: $status_code"
echo "响应: $body"

if [ "$status_code" -eq "200" ]; then
    print_success "小红书登录测试通过"
    
    # 尝试提取Token（简单方法）
    if echo "$body" | grep -q "accessToken"; then
        print_success "响应包含accessToken"
    else
        print_error "响应不包含accessToken"
    fi
    
    if echo "$body" | grep -q "refreshToken"; then
        print_success "响应包含refreshToken"
    else
        print_error "响应不包含refreshToken"
    fi
else
    print_error "小红书登录测试失败"
fi

echo ""
echo "=== 认证API简单测试完成 ==="
echo "注意事项："
echo "1. 确保MySQL数据库正在运行"
echo "2. 确保后端服务已启动 (mvn spring-boot:run)"
echo "3. 如有测试失败，请检查日志文件: logs/photography-shop.log"