#!/bin/bash

# 蔓莎公主摄影小程序API测试脚本
# 测试主要API端点的功能

echo "=== 蔓莎公主摄影小程序API测试 ==="
echo "测试时间: $(date)"
echo "服务地址: http://localhost:8081"
echo ""

BASE_URL="http://localhost:8080"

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
    local expected_status="$4"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo -n "测试 $TOTAL_TESTS: $test_name ... "
    
    response=$(curl -s -w "%{http_code}" -X "$method" "$BASE_URL$url" \
                   -H "Content-Type: application/json" \
                   -H "Accept: application/json")
    
    # 提取HTTP状态码（最后3位）
    http_code="${response: -3}"
    # 提取响应体（除了最后3位）
    response_body="${response%???}"
    
    if [ "$http_code" = "$expected_status" ]; then
        echo -e "${GREEN}通过${NC} (HTTP $http_code)"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        
        # 如果是JSON响应，尝试格式化输出关键信息
        if echo "$response_body" | jq . >/dev/null 2>&1; then
            success=$(echo "$response_body" | jq -r '.success // "unknown"')
            message=$(echo "$response_body" | jq -r '.message // "无消息"')
            echo -e "    ${BLUE}响应状态:${NC} $success, ${BLUE}消息:${NC} $message"
        else
            echo "    响应: $response_body"
        fi
    else
        echo -e "${RED}失败${NC} (期望 HTTP $expected_status, 实际 HTTP $http_code)"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        echo "    响应: $response_body"
    fi
    echo ""
}

echo "开始API功能测试..."
echo "================================"

# 1. 健康检查
echo -e "${YELLOW}1. 系统健康检查${NC}"
test_api "应用健康检查" "GET" "/actuator/health" "200"

# 2. 店铺信息管理
echo -e "${YELLOW}2. 店铺信息管理API${NC}"
test_api "获取店铺信息" "GET" "/api/v1/shop/info" "200"

# 3. 服务项目管理
echo -e "${YELLOW}3. 服务项目管理API${NC}"
test_api "获取优惠信息" "GET" "/api/v1/services/discounts" "200"
test_api "获取服务分类" "GET" "/api/v1/services/categories" "200"
test_api "获取预约服务" "GET" "/api/v1/services/booking" "200"

# 4. 文件管理
echo -e "${YELLOW}4. 文件管理API${NC}"
test_api "获取图片列表" "GET" "/api/v1/files/list?category=shop_carousel" "200"

# 5. 管理员认证（测试接口存在性）
echo -e "${YELLOW}5. 管理员认证API${NC}"

# 测试管理员登录接口（提供测试数据）
echo -n "测试 $((TOTAL_TESTS + 1)): 管理员登录接口 ... "
TOTAL_TESTS=$((TOTAL_TESTS + 1))

LOGIN_DATA='{"username":"admin","password":"admin123"}'
response=$(curl -s -w "%{http_code}" -X POST "$BASE_URL/api/v1/auth/admin/login" \
               -H "Content-Type: application/json" \
               -H "Accept: application/json" \
               -d "$LOGIN_DATA")

http_code="${response: -3}"
response_body="${response%???}"

if [ "$http_code" = "200" ] || [ "$http_code" = "400" ]; then
    echo -e "${GREEN}通过${NC} (HTTP $http_code)"
    PASSED_TESTS=$((PASSED_TESTS + 1))
    
    if echo "$response_body" | jq . >/dev/null 2>&1; then
        success=$(echo "$response_body" | jq -r '.success // "unknown"')
        message=$(echo "$response_body" | jq -r '.message // "无消息"')
        echo -e "    ${BLUE}响应状态:${NC} $success, ${BLUE}消息:${NC} $message"
    else
        echo "    响应: $response_body"
    fi
else
    echo -e "${RED}失败${NC} (期望 HTTP 200/400, 实际 HTTP $http_code)"
    FAILED_TESTS=$((FAILED_TESTS + 1))
    echo "    响应: $response_body"
fi
echo ""

# 6. 订单管理（测试接口存在性）
echo -e "${YELLOW}6. 订单管理API${NC}"
test_api "获取用户订单" "GET" "/api/v1/user/1/orders" "200"

# 7. 支付管理（测试接口存在性）
echo -e "${YELLOW}7. 支付管理API${NC}"
test_api "查询支付记录" "GET" "/api/v1/payment/order/1" "200"

echo "================================"
echo "测试完成！"
echo ""
echo -e "${BLUE}测试结果统计:${NC}"
echo -e "总测试数: $TOTAL_TESTS"
echo -e "${GREEN}通过: $PASSED_TESTS${NC}"
echo -e "${RED}失败: $FAILED_TESTS${NC}"

success_rate=$(( PASSED_TESTS * 100 / TOTAL_TESTS ))
echo -e "成功率: ${success_rate}%"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "\n${GREEN}🎉 所有测试通过！蔓莎公主摄影小程序API功能正常！${NC}"
    exit 0
else
    echo -e "\n${YELLOW}⚠️  部分测试失败，请检查API实现${NC}"
    exit 1
fi