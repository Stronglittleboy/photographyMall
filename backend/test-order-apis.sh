#!/bin/bash

# 订单管理API测试脚本
# 测试订单创建、查询、状态管理等功能

BASE_URL="http://localhost:8080/api/v1"
ADMIN_BASE_URL="http://localhost:8080/api/v1/admin"

echo "=== 蔓莎公主摄影小程序 - 订单管理API测试 ==="
echo "测试时间: $(date)"
echo "服务地址: $BASE_URL"
echo ""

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
    local expected_status="$5"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    echo -e "${BLUE}测试 $TOTAL_TESTS: $test_name${NC}"
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" "$url")
    elif [ "$method" = "POST" ]; then
        response=$(curl -s -w "\n%{http_code}" -X POST -H "Content-Type: application/json" -d "$data" "$url")
    elif [ "$method" = "PUT" ]; then
        response=$(curl -s -w "\n%{http_code}" -X PUT -H "Content-Type: application/json" -d "$data" "$url")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    echo "请求: $method $url"
    if [ -n "$data" ]; then
        echo "数据: $data"
    fi
    echo "响应状态: $http_code"
    echo "响应内容: $response_body"
    
    if [ "$http_code" = "$expected_status" ]; then
        echo -e "${GREEN}✓ 测试通过${NC}"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}✗ 测试失败 (期望状态码: $expected_status, 实际状态码: $http_code)${NC}"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    echo ""
}

# 等待服务启动
echo -e "${YELLOW}等待服务启动...${NC}"
sleep 2

# 1. 测试创建订单
echo -e "${YELLOW}=== 1. 订单创建测试 ===${NC}"

# 1.1 创建有效订单
test_api "创建有效订单" "POST" "$BASE_URL/orders" '{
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
    "notes": "希望拍摄清新风格的照片"
}' "200"

# 1.2 创建无效订单（缺少必填字段）
test_api "创建无效订单-缺少用户ID" "POST" "$BASE_URL/orders" '{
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
    "totalAmount": 299.00
}' "400"

# 1.3 创建无效订单（金额为0）
test_api "创建无效订单-金额为0" "POST" "$BASE_URL/orders" '{
    "userId": 1,
    "shopId": 1,
    "serviceItems": [
        {
            "serviceId": "1",
            "serviceName": "个人写真摄影",
            "price": 0.00,
            "quantity": 1,
            "subtotal": 0.00
        }
    ],
    "totalAmount": 0.00
}' "400"

# 2. 测试订单查询
echo -e "${YELLOW}=== 2. 订单查询测试 ===${NC}"

# 2.1 根据用户ID获取订单列表
test_api "根据用户ID获取订单列表" "GET" "$BASE_URL/user/1/orders" "" "200"

# 2.2 根据不存在的用户ID获取订单列表
test_api "根据不存在用户ID获取订单列表" "GET" "$BASE_URL/user/999/orders" "" "200"

# 2.3 根据订单号获取订单详情（需要先创建一个订单获取订单号）
# 这里使用一个假设的订单号进行测试
test_api "根据订单号获取订单详情" "GET" "$BASE_URL/orders/ORD20250103000001" "" "404"

# 3. 测试管理端订单查询
echo -e "${YELLOW}=== 3. 管理端订单查询测试 ===${NC}"

# 3.1 分页查询所有订单
test_api "分页查询所有订单" "GET" "$ADMIN_BASE_URL/orders?page=1&size=10" "" "200"

# 3.2 按状态筛选订单
test_api "按状态筛选订单" "GET" "$ADMIN_BASE_URL/orders?status=pending&page=1&size=10" "" "200"

# 3.3 按关键词搜索订单
test_api "按关键词搜索订单" "GET" "$ADMIN_BASE_URL/orders?keyword=ORD&page=1&size=10" "" "200"

# 4. 测试订单状态管理
echo -e "${YELLOW}=== 4. 订单状态管理测试 ===${NC}"

# 4.1 更新订单状态（使用假设的订单ID）
test_api "更新订单状态为已支付" "PUT" "$ADMIN_BASE_URL/orders/1/status" '{
    "status": "paid",
    "notes": "用户已完成微信支付"
}' "200"

# 4.2 更新订单状态为无效状态
test_api "更新订单状态为无效状态" "PUT" "$ADMIN_BASE_URL/orders/1/status" '{
    "status": "invalid_status",
    "notes": "测试无效状态"
}' "400"

# 4.3 取消订单
test_api "取消订单" "PUT" "$BASE_URL/orders/1/cancel?reason=用户主动取消" "" "" "200"

# 5. 测试订单统计
echo -e "${YELLOW}=== 5. 订单统计测试 ===${NC}"

# 5.1 获取订单统计信息
test_api "获取订单统计信息" "GET" "$ADMIN_BASE_URL/orders/stats" "" "200"

# 5.2 获取指定时间范围的订单统计
test_api "获取指定时间范围订单统计" "GET" "$ADMIN_BASE_URL/orders/stats?startDate=2025-01-01T00:00:00&endDate=2025-01-31T23:59:59" "" "200"

# 5.3 获取用户订单统计
test_api "获取用户订单统计" "GET" "$BASE_URL/user/1/orders/stats" "" "200"

# 6. 测试边界情况
echo -e "${YELLOW}=== 6. 边界情况测试 ===${NC}"

# 6.1 无效的页码参数
test_api "无效页码参数" "GET" "$ADMIN_BASE_URL/orders?page=0&size=10" "" "400"

# 6.2 无效的每页大小参数
test_api "无效每页大小参数" "GET" "$ADMIN_BASE_URL/orders?page=1&size=0" "" "400"

# 6.3 空的用户ID
test_api "空的用户ID" "GET" "$BASE_URL/user//orders" "" "404"

# 测试结果汇总
echo -e "${YELLOW}=== 测试结果汇总 ===${NC}"
echo "总测试数: $TOTAL_TESTS"
echo -e "通过测试: ${GREEN}$PASSED_TESTS${NC}"
echo -e "失败测试: ${RED}$FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}🎉 所有测试通过！${NC}"
    exit 0
else
    echo -e "${RED}❌ 有测试失败，请检查API实现${NC}"
    exit 1
fi