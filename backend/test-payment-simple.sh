#!/bin/bash

# 支付API简单测试脚本
# 快速验证支付核心功能

BASE_URL="http://localhost:8080/api/v1"

echo "=========================================="
echo "支付API简单测试"
echo "=========================================="

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 检查服务状态
echo "检查后端服务状态..."
if ! curl -s "$BASE_URL/actuator/health" > /dev/null; then
    echo -e "${RED}❌ 后端服务未启动，请先启动后端服务${NC}"
    echo "启动命令: cd backend && mvn spring-boot:run"
    exit 1
fi
echo -e "${GREEN}✓ 后端服务正常${NC}"

echo -e "\n开始测试支付核心功能..."

# 1. 创建支付订单
echo -e "\n${YELLOW}1. 创建支付订单${NC}"
create_response=$(curl -s -X POST "$BASE_URL/payment/create" \
    -H "Content-Type: application/json" \
    -d '{
        "orderId": 1,
        "amount": 299.00,
        "paymentMethod": "wechat",
        "userId": 1,
        "description": "个人写真摄影服务"
    }')

echo "响应: $create_response"

if [[ "$create_response" == *"success\":true"* ]]; then
    echo -e "${GREEN}✓ 创建支付订单成功${NC}"
    
    # 提取支付流水号
    payment_no=$(echo "$create_response" | grep -o '"paymentNo":"[^"]*"' | cut -d'"' -f4)
    echo "支付流水号: $payment_no"
    
    # 2. 查询支付状态
    echo -e "\n${YELLOW}2. 查询支付状态${NC}"
    query_response=$(curl -s -X GET "$BASE_URL/payment/query/$payment_no")
    echo "响应: $query_response"
    
    if [[ "$query_response" == *"success\":true"* ]]; then
        echo -e "${GREEN}✓ 查询支付状态成功${NC}"
    else
        echo -e "${RED}✗ 查询支付状态失败${NC}"
    fi
    
    # 3. 模拟支付回调
    echo -e "\n${YELLOW}3. 模拟支付回调通知${NC}"
    notify_response=$(curl -s -X POST "$BASE_URL/payment/notify" \
        -H "Content-Type: application/json" \
        -d '{
            "merchantOrderNo": "'$payment_no'",
            "thirdPartyOrderNo": "TP'$(date +%s)'",
            "amount": "299.00",
            "status": "success",
            "signature": "TEST_SIGNATURE"
        }')
    
    echo "响应: $notify_response"
    
    if [[ "$notify_response" == "SUCCESS" ]]; then
        echo -e "${GREEN}✓ 支付回调处理成功${NC}"
    else
        echo -e "${RED}✗ 支付回调处理失败${NC}"
    fi
    
    # 4. 再次查询支付状态
    echo -e "\n${YELLOW}4. 查询更新后的支付状态${NC}"
    final_query_response=$(curl -s -X GET "$BASE_URL/payment/query/$payment_no")
    echo "响应: $final_query_response"
    
    if [[ "$final_query_response" == *"success\":true"* ]]; then
        echo -e "${GREEN}✓ 查询更新后的支付状态成功${NC}"
    else
        echo -e "${RED}✗ 查询更新后的支付状态失败${NC}"
    fi
    
else
    echo -e "${RED}✗ 创建支付订单失败${NC}"
fi

# 5. 根据订单ID查询支付记录
echo -e "\n${YELLOW}5. 根据订单ID查询支付记录${NC}"
order_payments_response=$(curl -s -X GET "$BASE_URL/payment/order/1")
echo "响应: $order_payments_response"

if [[ "$order_payments_response" == *"success\":true"* ]]; then
    echo -e "${GREEN}✓ 根据订单ID查询支付记录成功${NC}"
else
    echo -e "${RED}✗ 根据订单ID查询支付记录失败${NC}"
fi

# 6. 处理超时支付订单
echo -e "\n${YELLOW}6. 处理超时支付订单${NC}"
timeout_response=$(curl -s -X POST "$BASE_URL/payment/timeout/handle")
echo "响应: $timeout_response"

if [[ "$timeout_response" == *"success\":true"* ]]; then
    echo -e "${GREEN}✓ 处理超时支付订单成功${NC}"
else
    echo -e "${RED}✗ 处理超时支付订单失败${NC}"
fi

# 7. 测试参数验证
echo -e "\n${YELLOW}7. 测试参数验证 (应该失败)${NC}"
validation_response=$(curl -s -X POST "$BASE_URL/payment/create" \
    -H "Content-Type: application/json" \
    -d '{}')

echo "响应: $validation_response"

if [[ "$validation_response" == *"error"* ]] || [[ "$validation_response" == *"400"* ]]; then
    echo -e "${GREEN}✓ 参数验证正常工作${NC}"
else
    echo -e "${RED}✗ 参数验证未正常工作${NC}"
fi

echo -e "\n=========================================="
echo -e "${YELLOW}支付API简单测试完成${NC}"
echo "=========================================="

echo -e "\n${GREEN}测试说明:${NC}"
echo "1. 创建支付订单 - 测试支付订单创建功能"
echo "2. 查询支付状态 - 测试支付状态查询功能"
echo "3. 支付回调通知 - 测试第三方支付回调处理"
echo "4. 查询更新状态 - 验证回调后状态更新"
echo "5. 订单支付记录 - 测试订单维度的支付查询"
echo "6. 超时订单处理 - 测试定时任务功能"
echo "7. 参数验证 - 测试输入参数验证"

echo -e "\n${YELLOW}注意事项:${NC}"
echo "• 当前使用模拟的第三方支付接口"
echo "• 实际项目中需要配置真实的支付网关"
echo "• 支付回调签名验证需要配置正确的密钥"
echo "• 建议在测试环境中使用沙箱支付接口"