#!/bin/bash

# 店铺信息API测试脚本
# 
# 用途：验证店铺信息相关API接口的功能正确性
# 使用方法：./test-shop-api.sh
# 
# 测试场景：
# 1. 获取店铺信息（公开接口）
# 2. 更新店铺信息（管理端接口）
# 3. 添加轮播图片
# 4. 删除轮播图片
# 5. 更新店铺公告
# 6. 参数验证测试
# 7. 错误处理测试

set -e  # 遇到错误立即退出

# 配置变量
BASE_URL="http://localhost:8080"
API_BASE="${BASE_URL}/api/v1"
ADMIN_TOKEN=""  # 管理员Token，实际使用时需要先登录获取

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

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

# 测试1: 获取店铺信息（公开接口）
test_get_shop_info() {
    local curl_cmd="curl -s -w '\n%{http_code}' -X GET '$API_BASE/shop/info' -H 'Content-Type: application/json'"
    run_test "获取店铺信息" "200" "$curl_cmd"
}

# 测试2: 更新店铺信息（管理端接口）
test_update_shop_info() {
    local shop_data='{
        "name": "蔓莎公主摄影工作室（测试更新）",
        "address": "北京市朝阳区测试路123号",
        "businessHours": "09:00-21:00",
        "notice": "测试公告：欢迎光临！",
        "latitude": 39.9042,
        "longitude": 116.4074,
        "guide": "地铁1号线测试站A出口步行5分钟",
        "parking": "门口免费停车位10个",
        "tags": ["写真", "证件照", "全家福"]
    }'
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X PUT '$API_BASE/shop/info' \
        -H 'Content-Type: application/json' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d '$shop_data'"
    
    run_test "更新店铺信息" "200" "$curl_cmd"
}

# 测试3: 添加轮播图片
test_add_carousel_image() {
    local image_url="https://example.com/test-image-$(date +%s).jpg"
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$API_BASE/shop/images' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d 'imageUrl=$image_url'"
    
    run_test "添加轮播图片" "200" "$curl_cmd"
}

# 测试4: 删除轮播图片
test_remove_carousel_image() {
    local image_url="https://example.com/test-image-to-delete.jpg"
    local curl_cmd="curl -s -w '\n%{http_code}' -X DELETE '$API_BASE/shop/images' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d 'imageUrl=$image_url'"
    
    run_test "删除轮播图片" "200" "$curl_cmd"
}

# 测试5: 更新店铺公告
test_update_notice() {
    local notice="测试公告：本月证件照8折优惠！更新时间：$(date)"
    local curl_cmd="curl -s -w '\n%{http_code}' -X PUT '$API_BASE/shop/notice' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d 'notice=$notice'"
    
    run_test "更新店铺公告" "200" "$curl_cmd"
}

# 测试6: 参数验证 - 店铺名称过长
test_validation_name_too_long() {
    local long_name=$(printf 'a%.0s' {1..101})  # 101个字符
    local shop_data="{\"name\": \"$long_name\"}"
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X PUT '$API_BASE/shop/info' \
        -H 'Content-Type: application/json' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d '$shop_data'"
    
    run_test "参数验证-店铺名称过长" "400" "$curl_cmd"
}

# 测试7: 参数验证 - 无效地理坐标
test_validation_invalid_coordinates() {
    local shop_data='{"name": "测试店铺", "latitude": 91.0}'  # 纬度超出范围
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X PUT '$API_BASE/shop/info' \
        -H 'Content-Type: application/json' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d '$shop_data'"
    
    run_test "参数验证-无效地理坐标" "400" "$curl_cmd"
}

# 测试8: 参数验证 - 营业时间格式错误
test_validation_invalid_business_hours() {
    local shop_data='{"name": "测试店铺", "businessHours": "9:00-21:00"}'  # 格式不正确
    
    local curl_cmd="curl -s -w '\n%{http_code}' -X PUT '$API_BASE/shop/info' \
        -H 'Content-Type: application/json' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d '$shop_data'"
    
    run_test "参数验证-营业时间格式错误" "400" "$curl_cmd"
}

# 测试9: 空参数验证
test_validation_empty_params() {
    local curl_cmd="curl -s -w '\n%{http_code}' -X POST '$API_BASE/shop/images' \
        -H 'Authorization: Bearer $ADMIN_TOKEN' \
        -d 'imageUrl='"
    
    run_test "参数验证-空参数" "400" "$curl_cmd"
}

# 测试10: 缓存头验证
test_cache_headers() {
    log_info "测试缓存头设置..."
    
    local response=$(curl -s -I "$API_BASE/shop/info")
    
    if echo "$response" | grep -q "Cache-Control: public, max-age=1800"; then
        log_success "✓ Cache-Control头设置正确"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "✗ Cache-Control头设置不正确"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    if echo "$response" | grep -q "ETag:"; then
        log_success "✓ ETag头设置正确"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        log_error "✗ ETag头设置不正确"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    
    TOTAL_TESTS=$((TOTAL_TESTS + 2))
    echo "----------------------------------------"
}

# 主函数
main() {
    echo "========================================="
    echo "店铺信息API测试脚本"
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
    log_info "开始执行API测试..."
    echo ""
    
    # 基础功能测试
    test_get_shop_info
    test_update_shop_info
    test_add_carousel_image
    test_remove_carousel_image
    test_update_notice
    
    # 参数验证测试
    test_validation_name_too_long
    test_validation_invalid_coordinates
    test_validation_invalid_business_hours
    test_validation_empty_params
    
    # 缓存头测试
    test_cache_headers
    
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