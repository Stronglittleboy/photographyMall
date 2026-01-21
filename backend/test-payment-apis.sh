#!/bin/bash

# 支付API接口测试脚本
# 测试支付相关的所有API接口功能

BASE_URL="http://localhost:8080/api/v1"
PAYMENT_NO=""
ORDER_ID=1

echo "=========================================="
echo "支付API接口测试开始"
echo "=========================================="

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
    echo -e "\n${YELLOW}测试 $TOTAL_TESTS: $test_name${NC}"
    echo "请求: $method $url"
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" -X GET "$url" \
            -H "Content-Type: application/json")
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
            -H "Content-Type: application/json" \
            -d "$data")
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
        
        # 提取支付流水号 (用于后续测试)
        if [[ "$test_name" == *"创建支付订单"* ]] && [[ "$response_body" == *"paymentNo"* ]]; then
            PAYMENT_NO=$(echo "$response_body" | grep -o '"paymentNo":"[^"]*"' | cut -d'"' -f4)
            echo "提取到支付流水号: $PAYMENT_NO"
        fi
    else
        echo -e "${RED}✗ 测试失败 (期望状态码: $expected_status, 实际状态码: $http_code)${NC}"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

# 等待服务启动
echo "检查服务是否启动..."
for i in {1..30}; do
    if curl -s "$BASE_URL/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}服务已启动${NC}"
        break
    fi
    if [ $i -eq 30 ]; then
        echo -e "${RED}服务启动超时，请检查后端服务是否正常运行${NC}"
        exit 1
    fi
    echo "等待服务启动... ($i/30)"
    sleep 2
done

echo -e "\n开始执行支付API测试..."

# 1. 创建支付订单 - 成功案例
test_api "创建支付订单 - 微信支付" "POST" "$BASE_URL/payment/create" '{
    "orderId": 1,
    "amount": 299.00,
    "paymentMethod": "wechat",
    "userId": 1,
    "description": "个人写真摄影服务"
}' "200"

# 2. 创建支付订单 - 支付宝
test_api "创建支付订单 - 支付宝" "POST" "$BASE_URL/payment/create" '{
    "orderId": 2,
    "amount": 399.00,
    "paymentMethod": "alipay",
    "userId": 1,
    "description": "情侣写真摄影服务"
}' "200"

# 3. 创建支付订单 - 参数验证失败
test_api "创建支付订单 - 缺少必填参数" "POST" "$BASE_URL/payment/create" '{
    "amount": 299.00,
    "paymentMethod": "wechat"
}' "400"

# 4. 创建支付订单 - 金额为负数
test_api "创建支付订单 - 金额为负数" "POST" "$BASE_URL/payment/create" '{
    "orderId": 1,
    "amount": -100.00,
    "paymentMethod": "wechat",
    "userId": 1
}' "400"

# 5. 查询支付状态 - 使用创建的支付流水号
if [ -n "$PAYMENT_NO" ]; then
    test_api "查询支付状态 - 有效支付流水号" "GET" "$BASE_URL/payment/query/$PAYMENT_NO" "" "200"
else
    test_api "查询支付状态 - 模拟支付流水号" "GET" "$BASE_URL/payment/query/PAY202501031234567890" "" "404"
fi

# 6. 查询支付状态 - 无效支付流水号
test_api "查询支付状态 - 无效支付流水号" "GET" "$BASE_URL/payment/query/INVALID_PAYMENT_NO" "" "404"

# 7. 根据订单ID查询支付记录
test_api "根据订单ID查询支付记录" "GET" "$BASE_URL/payment/order/$ORDER_ID" "" "200"

# 8. 根据订单ID查询支付记录 - 不存在的订单
test_api "根据订单ID查询支付记录 - 不存在的订单" "GET" "$BASE_URL/payment/order/99999" "" "200"

# 9. 模拟支付回调通知 - 成功
test_api "支付回调通知 - 支付成功" "POST" "$BASE_URL/payment/notify" '{
    "merchantOrderNo": "PAY202501031234567890",
    "thirdPartyOrderNo": "TP1704268800000",
    "amount": "299.00",
    "status": "success",
    "signature": "ABC123DEF456",
    "paidAt": "2025-01-03T10:30:00"
}' "200"

# 10. 模拟支付回调通知 - 失败
test_api "支付回调通知 - 支付失败" "POST" "$BASE_URL/payment/notify" '{
    "merchantOrderNo": "PAY202501031234567890",
    "thirdPartyOrderNo": "TP1704268800000",
    "amount": "299.00",
    "status": "failed",
    "signature": "ABC123DEF456"
}' "200"

# 11. 模拟支付回调通知 - 签名验证失败
test_api "支付回调通知 - 签名验证失败" "POST" "$BASE_URL/payment/notify" '{
    "merchantOrderNo": "PAY202501031234567890",
    "thirdPartyOrderNo": "TP1704268800000",
    "amount": "299.00",
    "status": "success",
    "signature": "INVALID_SIGNATURE"
}' "400"

# 12. 取消支付
if [ -n "$PAYMENT_NO" ]; then
    test_api "取消支付 - 有效支付流水号" "POST" "$BASE_URL/payment/cancel/$PAYMENT_NO" "" "200"
else
    test_api "取消支付 - 模拟支付流水号" "POST" "$BASE_URL/payment/cancel/PAY202501031234567890" "" "400"
fi

# 13. 取消支付 - 无效支付流水号
test_api "取消支付 - 无效支付流水号" "POST" "$BASE_URL/payment/cancel/INVALID_PAYMENT_NO" "" "400"

# 14. 申请退款
test_api "申请退款 - 有效请求" "POST" "$BASE_URL/payment/refund/PAY202501031234567890" '{
    "refundAmount": 299.00,
    "reason": "用户申请退款"
}' "400"

# 15. 申请退款 - 退款金额超过支付金额
test_api "申请退款 - 退款金额超过支付金额" "POST" "$BASE_URL/payment/refund/PAY202501031234567890" '{
    "refundAmount": 500.00,
    "reason": "用户申请退款"
}' "400"

# 16. 同步支付状态
test_api "同步支付状态 - 有效支付流水号" "POST" "$BASE_URL/payment/sync/PAY202501031234567890" "" "404"

# 17. 同步支付状态 - 无效支付流水号
test_api "同步支付状态 - 无效支付流水号" "POST" "$BASE_URL/payment/sync/INVALID_PAYMENT_NO" "" "404"

# 18. 处理超时支付订单
test_api "处理超时支付订单" "POST" "$BASE_URL/payment/timeout/handle" "" "200"

# 19. 测试并发创建支付订单
echo -e "\n${YELLOW}测试并发创建支付订单...${NC}"
for i in {1..3}; do
    test_api "并发创建支付订单 - 第$i次" "POST" "$BASE_URL/payment/create" '{
        "orderId": '$i',
        "amount": 199.00,
        "paymentMethod": "wechat",
        "userId": 1,
        "description": "并发测试订单'$i'"
    }' "200" &
done
wait

# 20. 测试支付流程完整性
echo -e "\n${YELLOW}测试支付流程完整性...${NC}"
# 创建订单 -> 查询状态 -> 模拟支付成功 -> 再次查询状态
FLOW_PAYMENT_NO=""

# 创建支付订单
response=$(curl -s -X POST "$BASE_URL/payment/create" \
    -H "Content-Type: application/json" \
    -d '{
        "orderId": 100,
        "amount": 99.00,
        "paymentMethod": "wechat",
        "userId": 1,
        "description": "流程测试订单"
    }')

if [[ "$response" == *"paymentNo"* ]]; then
    FLOW_PAYMENT_NO=$(echo "$response" | grep -o '"paymentNo":"[^"]*"' | cut -d'"' -f4)
    echo "流程测试支付流水号: $FLOW_PAYMENT_NO"
    
    # 查询初始状态
    test_api "流程测试 - 查询初始状态" "GET" "$BASE_URL/payment/query/$FLOW_PAYMENT_NO" "" "200"
    
    # 模拟支付成功回调
    test_api "流程测试 - 模拟支付成功" "POST" "$BASE_URL/payment/notify" '{
        "merchantOrderNo": "'$FLOW_PAYMENT_NO'",
        "thirdPartyOrderNo": "TP'$(date +%s)'",
        "amount": "99.00",
        "status": "success",
        "signature": "FLOW_TEST_SIGNATURE"
    }' "400"
    
    # 查询最终状态
    test_api "流程测试 - 查询最终状态" "GET" "$BASE_URL/payment/query/$FLOW_PAYMENT_NO" "" "200"
fi

# 输出测试结果统计
echo -e "\n=========================================="
echo -e "${YELLOW}支付API接口测试完成${NC}"
echo "=========================================="
echo -e "总测试数: $TOTAL_TESTS"
echo -e "${GREEN}通过: $PASSED_TESTS${NC}"
echo -e "${RED}失败: $FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "\n${GREEN}🎉 所有测试通过！${NC}"
    exit 0
else
    echo -e "\n${RED}❌ 有 $FAILED_TESTS 个测试失败${NC}"
    exit 1
fi