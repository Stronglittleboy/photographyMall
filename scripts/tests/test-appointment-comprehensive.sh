#!/bin/bash

# 蔓莎公主摄影小程序 - 预约管理系统综合测试脚本
# 
# @author Kiro
# @since 2024-12-20

BASE_URL="http://localhost:8080"
API_BASE="$BASE_URL/api/v1"

echo "=========================================="
echo "蔓莎公主摄影小程序 - 预约管理系统综合测试"
echo "=========================================="
echo ""

# 测试计数器
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 测试函数
test_api() {
    local test_name="$1"
    local method="$2"
    local url="$3"
    local data="$4"
    local expected_success="$5"
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    
    echo "测试 $TOTAL_TESTS: $test_name"
    
    if [ "$method" = "POST" ]; then
        response=$(curl -s -X POST "$url" -H "Content-Type: application/json" -d "$data")
    else
        response=$(curl -s -X GET "$url" -H "Content-Type: application/json")
    fi
    
    echo "响应: $response"
    
    # 检查响应中是否包含预期的success值
    if echo "$response" | grep -q "\"success\":$expected_success"; then
        echo "✅ 通过"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo "❌ 失败"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
    echo ""
}

# 1. 检查服务器连接
echo "1. 检查服务器连接状态..."
health_response=$(curl -s "$BASE_URL/actuator/health")
echo "健康检查响应: $health_response"
echo ""

# 2. 测试用户预约查询 - 空列表
test_api "查询用户预约列表(空)" "GET" "$API_BASE/services/user/appointments?userId=999" "" "true"

# 3. 测试用户预约查询 - 无用户ID
test_api "查询用户预约列表(无用户ID)" "GET" "$API_BASE/services/user/appointments" "" "false"

# 4. 测试用户预约查询 - 无效用户ID
test_api "查询用户预约列表(无效用户ID)" "GET" "$API_BASE/services/user/appointments?userId=abc" "" "false"

# 5. 测试预约创建 - 正常情况
test_api "创建预约(正常)" "POST" "$API_BASE/services/booking" '{
    "serviceId": 1,
    "serviceType": "个人写真摄影",
    "appointmentTime": "2026-01-05 10:00:00",
    "duration": 60,
    "customerName": "张小姐",
    "customerPhone": "13812345678",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "userId": 1001,
    "notes": "希望拍摄清新风格"
}' "true"

# 6. 测试预约创建 - 缺少必填字段
test_api "创建预约(缺少服务ID)" "POST" "$API_BASE/services/booking" '{
    "serviceType": "个人写真摄影",
    "appointmentTime": "2026-01-05 11:00:00",
    "duration": 60,
    "customerName": "李小姐",
    "customerPhone": "13987654321",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "userId": 1002
}' "false"

# 7. 测试预约创建 - 无效手机号
test_api "创建预约(无效手机号)" "POST" "$API_BASE/services/booking" '{
    "serviceId": 1,
    "serviceType": "个人写真摄影",
    "appointmentTime": "2026-01-05 12:00:00",
    "duration": 60,
    "customerName": "王小姐",
    "customerPhone": "123456",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "userId": 1003
}' "false"

# 8. 测试预约创建 - 过去时间
test_api "创建预约(过去时间)" "POST" "$API_BASE/services/booking" '{
    "serviceId": 1,
    "serviceType": "个人写真摄影",
    "appointmentTime": "2023-01-01 10:00:00",
    "duration": 60,
    "customerName": "赵小姐",
    "customerPhone": "13666777888",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "userId": 1004
}' "false"

# 9. 测试其他服务接口
test_api "获取优惠信息" "GET" "$API_BASE/services/discount-items" "" "true"
test_api "获取服务分类" "GET" "$API_BASE/services/service-categories" "" "true"
test_api "获取预约服务" "GET" "$API_BASE/services/booking" "" "true"

# 测试总结
echo "=========================================="
echo "测试总结"
echo "=========================================="
echo "总测试数: $TOTAL_TESTS"
echo "通过测试: $PASSED_TESTS"
echo "失败测试: $FAILED_TESTS"

if [ $FAILED_TESTS -eq 0 ]; then
    echo "🎉 所有测试通过！预约管理系统功能正常。"
    exit 0
else
    echo "⚠️  有 $FAILED_TESTS 个测试失败，需要进一步检查。"
    exit 1
fi