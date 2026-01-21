#!/bin/bash

# 测试订单和支付API接口
# 订单和支付管理系统功能验证脚本

echo "=== 蔓莎公主摄影小程序 - 订单和支付API测试 ==="
echo "测试时间: $(date)"
echo ""

BASE_URL="http://localhost:8080"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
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
    local expected_status="$5"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo -n "测试 $TOTAL_TESTS: $test_name ... "
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "%{http_code}" -X GET "$BASE_URL$url" \
                       -H "Content-Type: application/json" \
                       -H "Accept: application/json")
    else
        response=$(curl -s -w "%{http_code}" -X "$method" "$BASE_URL$url" \
                       -H "Content-Type: application/json" \
                       -H "Accept: application/json" \
                       -d "$data")
    fi
    
    # 提取HTTP状态码（最后3位）
    http_code="${response: -3}"
    # 提取响应体（除了最后3位）
    response_body="${response%???}"
    
    if [ "$http_code" = "$expected_status" ]; then
        echo -e "${GREEN}通过${NC} (HTTP $http_code)"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        
        # 如果是JSON响应，尝试格式化输出
        if echo "$response_body" | jq . >/dev/null 2>&1; then
            echo "    响应: $(echo "$response_body" | jq -c .)"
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

echo "开始测试订单管理API..."
echo "================================"

# 1. 测试创建订单
echo "1. 订单创建功能测试"
ORDER_DATA='{
    "userId": 1,
    "shopId": 1,
    "serviceItems": [
        {
            "serviceId": "1",
            "serviceName": "个人写真摄影",
            "price": 299.00,
            "quantity": 1,
            "subtotal": 299.00
        }
    ],
    "totalAmount": 299.00,
    "paymentMethod": "wechat",
    "notes": "测试订单"
}'

test_api "创建订单" "POST" "/api/v1/orders" "$ORDER_DATA" "200"

# 2. 测试获取用户订单列表
echo "2. 用户订单查询功能测试"
test_api "获取用户订单列表" "GET" "/api/v1/user/1/orders" "" "200"

# 3. 测试获取订单详情（使用示例订单号）
echo "3. 订单详情查询功能测试"
test_api "获取订单详情" "GET" "/api/v1/orders/ORD20250103000001" "" "404"

# 4. 测试管理端订单列表查询
echo "4. 管理端订单管理功能测试"
test_api "管理端订单列表" "GET" "/api/v1/admin/orders?page=1&size=10" "" "200"

# 5. 测试订单统计
echo "5. 订单统计功能测试"
test_api "获取订单统计" "GET" "/api/v1/admin/orders/stats" "" "200"

echo "开始测试支付管理API..."
echo "================================"

# 6. 测试创建支付订单
echo "6. 支付订单创建功能测试"
PAYMENT_DATA='{
    "orderId": 1,
    "amount": 299.00,
    "paymentMethod": "wechat",
    "userId": 1,
    "description": "个人写真摄影服务"
}'

test_api "创建支付订单" "POST" "/api/v1/payment/create" "$PAYMENT_DATA" "200"

# 7. 测试查询支付状态
echo "7. 支付状态查询功能测试"
test_api "查询支付状态" "GET" "/api/v1/payment/query/PAY202501031234567890" "" "404"

# 8. 测试根据订单ID查询支付记录
echo "8. 订单支付记录查询功能测试"
test_api "查询订单支付记录" "GET" "/api/v1/payment/order/1" "" "200"

# 9. 测试支付回调处理
echo "9. 支付回调处理功能测试"
NOTIFY_DATA='{
    "merchantOrderNo": "PAY202501031234567890",
    "thirdPartyOrderNo": "TP1704268800000",
    "amount": "299.00",
    "status": "success",
    "signature": "ABC123DEF456"
}'

test_api "支付回调处理" "POST" "/api/v1/payment/notify" "$NOTIFY_DATA" "400"

# 10. 测试取消支付
echo "10. 支付取消功能测试"
test_api "取消支付" "POST" "/api/v1/payment/cancel/PAY202501031234567890" "" "400"

# 11. 测试同步支付状态
echo "11. 支付状态同步功能测试"
test_api "同步支付状态" "POST" "/api/v1/payment/sync/PAY202501031234567890" "" "404"

# 12. 测试处理超时支付订单
echo "12. 超时支付处理功能测试"
test_api "处理超时支付订单" "POST" "/api/v1/payment/timeout/handle" "" "200"

echo "================================"
echo "测试完成！"
echo ""
echo "测试结果统计:"
echo -e "总测试数: $TOTAL_TESTS"
echo -e "${GREEN}通过: $PASSED_TESTS${NC}"
echo -e "${RED}失败: $FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "\n${GREEN}🎉 所有测试通过！订单和支付管理系统功能正常！${NC}"
    exit 0
else
    echo -e "\n${YELLOW}⚠️  部分测试失败，请检查服务器状态和API实现${NC}"
    exit 1
fi