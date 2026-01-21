#!/bin/bash

# 管理员登录API测试脚本
# 
# 用途：验证管理员登录相关API接口的功能正确性
# 使用方法：./test-admin-login.sh
# 
# 测试场景：
# 1. 管理员登录（正确用户名密码）
# 2. 管理员登录（错误用户名密码）
# 3. 获取管理员信息（使用Token）
# 4. Token刷新
# 5. 管理员退出登录
# 6. 参数验证测试

set -e  # 遇到错误立即退出

# 配置变量
BASE_URL="http://localhost:8080"
API_BASE="${BASE_URL}/api/v1"
ADMIN_API="${API_BASE}/auth/admin"

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 全局变量存储Token
ACCESS_TOKEN=""
REFRESH_TOKEN=""

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 测试结果统计
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 执行测试并检查结果
run_test() {
    local test_name="$1"
    local expected_status="$2"
    local curl_command="$3"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    log_info "执行测试: $test_name"
    
    # 执行curl命令并获取HTTP状态码
    local response=$(eval "$curl_command")
    local status_code=$(echo "$response" | tail -n1)
    local response_body=$(echo "$response" | head -n -1)
    
    # 检查状态码
    if [ "$status_code" = "$expected_status" ]; then
        log_success "✓ $test_name - 状态码: $status_code"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        
        # 如果是JSON响应，格式化输出
        if echo "$response_body" | jq . >/dev/null 2>&1; then
            echo "$response_body" | jq .
        else
            echo "$response_body"
        fi
        
        # 如果是登录成功，提取Token
        if [ "$test_name" = "管理员登录-正确凭据" ] && [ "$status_code" = "200" ]; then
            ACCESS_TOKEN=$(echo "$response_body" | jq -r '.data.accessToken // empty')
            REFRESH_TOKEN=$(echo "$response_body" | jq -r '.data.refreshToken // empty')
            log_info "提取到Access Token: ${ACCESS_TOKEN:0:50}..."
            log_info "提取到Refresh Token: ${REFRESH_TOKEN:0:50}..."
        fi
        
        # 如果是Token刷新成功，更新Token
        if [ "$test_name" = "Token刷新" ] && [ "$status_code" = "200" ]; then
            ACCESS_TOKEN=$(echo "$response_body" | jq -r '.data.accessToken // empty')
            REFRESH_TOKEN=$(echo "$response_body" | jq -r '.data.refreshToken // empty')
            log_info "更新Access Token: ${ACCESS_TOKEN:0:50}..."
            log_info "更新Refresh Token: ${REFRESH_TOKEN:0:50}..."
        fi
        
    else
        log_error "✗ $test_name - 期望状态码: $expected_status, 实际状态码: $status_code"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        echo "响应内容: $response_body"
    fi
    
    echo "----------------------------------------"
}

# 检查服务是否启动
check_service() {
    log_info "检查后端服务是否启动..."
    
    if curl -s --connect-timeout 5 "$BASE_URL/actuator/health" >/dev/null 2>&1; then
        log_success "后端服务已启动"
    else
        log_error "后端服务未启动，请先启动服务"
        log_info "启动命令: cd backend && mvn spring-boot:run"
        exit 1
    fi
}

# 测试1: 管理员登录 - 正确凭据
test_admin_login_success() {
    local login_data='{
        "username": "admin",
        "password": "admin123"
    }'
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/login' \
        -H 'Content-Type: application/json' \
        -d '$login_data'"
    
    run_test "管理员登录-正确凭据" "200" "$curl_cmd"
}

# 测试2: 管理员登录 - 错误凭据
test_admin_login_failure() {
    local login_data='{
        "username": "admin",
        "password": "wrongpassword"
    }'
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/login' \
        -H 'Content-Type: application/json' \
        -d '$login_data'"
    
    run_test "管理员登录-错误凭据" "400" "$curl_cmd"
}

# 测试3: 管理员登录 - 缺少参数
test_admin_login_missing_params() {
    local login_data='{
        "username": "admin"
    }'
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/login' \
        -H 'Content-Type: application/json' \
        -d '$login_data'"
    
    run_test "管理员登录-缺少密码" "400" "$curl_cmd"
}

# 测试4: 获取管理员信息 - 有效Token
test_get_admin_info_success() {
    if [ -z "$ACCESS_TOKEN" ]; then
        log_warning "跳过测试：获取管理员信息（无有效Token）"
        return
    fi
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X GET '$ADMIN_API/info' \
        -H 'Authorization: Bearer $ACCESS_TOKEN'"
    
    run_test "获取管理员信息-有效Token" "200" "$curl_cmd"
}

# 测试5: 获取管理员信息 - 无Token
test_get_admin_info_no_token() {
    local curl_cmd="curl -s -w '\n%{http_code}' -X GET '$ADMIN_API/info'"
    
    run_test "获取管理员信息-无Token" "401" "$curl_cmd"
}

# 测试6: 获取管理员信息 - 无效Token
test_get_admin_info_invalid_token() {
    local curl_cmd="curl -s -w '\n%{http_code}' -X GET '$ADMIN_API/info' \
        -H 'Authorization: Bearer invalid_token_here'"
    
    run_test "获取管理员信息-无效Token" "401" "$curl_cmd"
}

# 测试7: Token刷新 - 有效Refresh Token
test_refresh_token_success() {
    if [ -z "$REFRESH_TOKEN" ]; then
        log_warning "跳过测试：Token刷新（无有效Refresh Token）"
        return
    fi
    
    local refresh_data="{
        \"refreshToken\": \"$REFRESH_TOKEN\"
    }"
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/refresh' \
        -H 'Content-Type: application/json' \
        -d '$refresh_data'"
    
    run_test "Token刷新" "200" "$curl_cmd"
}

# 测试8: Token刷新 - 无效Refresh Token
test_refresh_token_invalid() {
    local refresh_data='{
        "refreshToken": "invalid_refresh_token"
    }'
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/refresh' \
        -H 'Content-Type: application/json' \
        -d '$refresh_data'"
    
    run_test "Token刷新-无效Token" "401" "$curl_cmd"
}

# 测试9: Token刷新 - 缺少参数
test_refresh_token_missing_param() {
    local refresh_data='{}'
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/refresh' \
        -H 'Content-Type: application/json' \
        -d '$refresh_data'"
    
    run_test "Token刷新-缺少参数" "400" "$curl_cmd"
}

# 测试10: 管理员退出登录
test_admin_logout() {
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$ADMIN_API/logout'"
    
    run_test "管理员退出登录" "200" "$curl_cmd"
}

# 测试11: 验证Token格式
test_token_format() {
    if [ -z "$ACCESS_TOKEN" ]; then
        log_warning "跳过测试：Token格式验证（无有效Token）"
        return
    fi
    
    log_info "验证Token格式..."
    
    # JWT Token应该有3个部分，用.分隔
    local token_parts=$(echo "$ACCESS_TOKEN" | tr '.' '\n' | wc -l)
    
    if [ "$token_parts" -eq 3 ]; then
        log_success "✓ Token格式验证 - JWT格式正确（3个部分）"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "✗ Token格式验证 - JWT格式不正确（应该有3个部分，实际有$token_parts个）"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo "----------------------------------------"
}

# 测试12: 验证响应格式
test_response_format() {
    log_info "验证响应格式一致性..."
    
    local login_data='{
        "username": "admin",
        "password": "admin123"
    }'
    
    local response=$(curl -s -X POST "$ADMIN_API/login" \
        -H 'Content-Type: application/json' \
        -d "$login_data")
    
    # 检查必要字段
    local has_success=$(echo "$response" | jq 'has("success")')
    local has_data=$(echo "$response" | jq 'has("data")')
    local has_message=$(echo "$response" | jq 'has("message")')
    local has_timestamp=$(echo "$response" | jq 'has("timestamp")')
    
    if [ "$has_success" = "true" ] && [ "$has_data" = "true" ] && [ "$has_message" = "true" ] && [ "$has_timestamp" = "true" ]; then
        log_success "✓ 响应格式验证 - 包含所有必要字段"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "✗ 响应格式验证 - 缺少必要字段"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        echo "响应内容: $response"
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo "----------------------------------------"
}

# 主函数
main() {
    echo "========================================="
    echo "管理员登录API测试脚本"
    echo "========================================="
    
    # 检查依赖
    if ! command -v curl &> /dev/null; then
        log_error "curl命令未找到，请先安装curl"
        exit 1
    fi
    
    if ! command -v jq &> /dev/null; then
        log_warning "jq命令未找到，JSON响应将不会格式化显示"
    fi
    
    # 检查服务状态
    check_service
    
    # 执行测试
    log_info "开始执行登录API测试..."
    echo ""
    
    # 登录相关测试
    test_admin_login_success
    test_admin_login_failure
    test_admin_login_missing_params
    
    # 管理员信息测试
    test_get_admin_info_success
    test_get_admin_info_no_token
    test_get_admin_info_invalid_token
    
    # Token刷新测试
    test_refresh_token_success
    test_refresh_token_invalid
    test_refresh_token_missing_param
    
    # 退出登录测试
    test_admin_logout
    
    # 格式验证测试
    test_token_format
    test_response_format
    
    # 输出测试结果
    echo "========================================="
    echo "测试结果统计"
    echo "========================================="
    log_info "总测试数: $TOTAL_TESTS"
    log_success "通过测试: $PASSED_TESTS"
    log_error "失败测试: $FAILED_TESTS"
    
    if [ $FAILED_TESTS -eq 0 ]; then
        log_success "🎉 所有测试通过！"
        exit 0
    else
        log_error "❌ 有测试失败，请检查相关功能"
        exit 1
    fi
}

# 执行主函数
main "$@"