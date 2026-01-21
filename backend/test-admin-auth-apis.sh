#!/bin/bash

# 管理员认证API测试脚本
# 测试管理员登录、获取信息、Token刷新等功能
# 
# 使用方法: ./test-admin-auth-apis.sh
# 环境要求: 后端服务运行在 http://localhost:8080

echo "=========================================="
echo "管理员认证API测试脚本"
echo "=========================================="

# 设置基础URL
BASE_URL="http://localhost:8080/api/v1/auth/admin"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 测试结果统计
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 测试函数
test_api() {
    local test_name="$1"
    local method="$2"
    local url="$3"
    local data="$4"
    local headers="$5"
    local expected_status="$6"
    
    echo -e "\n${BLUE}测试: $test_name${NC}"
    echo "请求: $method $url"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    
    if [ -n "$data" ]; then
        if [ -n "$headers" ]; then
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
                -H "Content-Type: application/json" \
                -H "$headers" \
                -d "$data")
        else
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
                -H "Content-Type: application/json" \
                -d "$data")
        fi
    else
        if [ -n "$headers" ]; then
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
                -H "$headers")
        else
            response=$(curl -s -w "\n%{http_code}" -X "$method" "$url")
        fi
    fi
    
    # 分离响应体和状态码
    http_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    echo "响应状态码: $http_code"
    echo "响应内容: $response_body"
    
    # 检查状态码
    if [ "$http_code" = "$expected_status" ]; then
        echo -e "${GREEN}✓ 测试通过${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        
        # 如果是登录成功，提取Token
        if [ "$test_name" = "管理员登录" ] && [ "$http_code" = "200" ]; then
            ACCESS_TOKEN=$(echo "$response_body" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
            REFRESH_TOKEN=$(echo "$response_body" | grep -o '"refreshToken":"[^"]*"' | cut -d'"' -f4)
            echo "提取到Access Token: ${ACCESS_TOKEN:0:20}..."
            echo "提取到Refresh Token: ${REFRESH_TOKEN:0:20}..."
        fi
    else
        echo -e "${RED}✗ 测试失败 (期望状态码: $expected_status, 实际: $http_code)${NC}"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

# 开始测试
echo -e "\n${YELLOW}开始执行管理员认证API测试...${NC}"

# 1. 测试管理员登录 - 成功案例
test_api "管理员登录" "POST" "$BASE_URL/login" \
    '{"username":"admin","password":"admin123","rememberMe":false}' \
    "" "200"

# 2. 测试管理员登录 - 用户名错误
test_api "管理员登录-用户名错误" "POST" "$BASE_URL/login" \
    '{"username":"wrong_user","password":"admin123","rememberMe":false}' \
    "" "400"

# 3. 测试管理员登录 - 密码错误
test_api "管理员登录-密码错误" "POST" "$BASE_URL/login" \
    '{"username":"admin","password":"wrong_password","rememberMe":false}' \
    "" "400"

# 4. 测试管理员登录 - 参数验证失败
test_api "管理员登录-参数验证失败" "POST" "$BASE_URL/login" \
    '{"username":"","password":"123","rememberMe":false}' \
    "" "400"

# 5. 测试获取管理员信息 - 需要Token
if [ -n "$ACCESS_TOKEN" ]; then
    test_api "获取管理员信息" "GET" "$BASE_URL/info" \
        "" "Authorization: Bearer $ACCESS_TOKEN" "200"
else
    echo -e "\n${RED}跳过获取管理员信息测试 - 未获取到有效Token${NC}"
fi

# 6. 测试获取管理员信息 - 无Token
test_api "获取管理员信息-无Token" "GET" "$BASE_URL/info" \
    "" "" "401"

# 7. 测试获取管理员信息 - 无效Token
test_api "获取管理员信息-无效Token" "GET" "$BASE_URL/info" \
    "" "Authorization: Bearer invalid_token" "401"

# 8. 测试Token刷新 - 需要Refresh Token
if [ -n "$REFRESH_TOKEN" ]; then
    test_api "Token刷新" "POST" "$BASE_URL/refresh" \
        "{\"refreshToken\":\"$REFRESH_TOKEN\"}" \
        "" "200"
else
    echo -e "\n${RED}跳过Token刷新测试 - 未获取到有效Refresh Token${NC}"
fi

# 9. 测试Token刷新 - 无效Token
test_api "Token刷新-无效Token" "POST" "$BASE_URL/refresh" \
    '{"refreshToken":"invalid_refresh_token"}' \
    "" "400"

# 10. 测试管理员登出
if [ -n "$ACCESS_TOKEN" ]; then
    test_api "管理员登出" "POST" "$BASE_URL/logout" \
        "" "Authorization: Bearer $ACCESS_TOKEN" "200"
else
    echo -e "\n${RED}跳过管理员登出测试 - 未获取到有效Token${NC}"
fi

# 11. 测试管理员登出 - 无Token
test_api "管理员登出-无Token" "POST" "$BASE_URL/logout" \
    "" "" "401"

# 12. 测试检查用户名是否存在
test_api "检查用户名存在" "GET" "$BASE_URL/check-username?username=admin" \
    "" "" "200"

# 13. 测试检查不存在的用户名
test_api "检查用户名不存在" "GET" "$BASE_URL/check-username?username=nonexistent" \
    "" "" "200"

# 14. 测试检查邮箱是否存在
test_api "检查邮箱存在" "GET" "$BASE_URL/check-email?email=admin@example.com" \
    "" "" "200"

# 15. 测试检查不存在的邮箱
test_api "检查邮箱不存在" "GET" "$BASE_URL/check-email?email=nonexistent@example.com" \
    "" "" "200"

# 输出测试结果统计
echo -e "\n=========================================="
echo -e "${BLUE}测试结果统计${NC}"
echo "=========================================="
echo -e "总测试数: $TOTAL_TESTS"
echo -e "${GREEN}通过: $PASSED_TESTS${NC}"
echo -e "${RED}失败: $FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "\n${GREEN}🎉 所有测试通过！${NC}"
    exit 0
else
    echo -e "\n${RED}❌ 有测试失败，请检查API实现${NC}"
    exit 1
fi