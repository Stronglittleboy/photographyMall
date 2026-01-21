#!/bin/bash

# 蔓莎公主摄影小程序 - 预约管理系统API测试脚本
# 
# 功能说明：
# 1. 测试预约创建接口 (POST /api/v1/services/booking)
# 2. 测试用户预约查询接口 (GET /api/v1/services/user/appointments)
# 3. 测试预约时间冲突检测
# 4. 测试预约状态管理
# 5. 测试并发预约处理
#
# 使用方法：
# chmod +x test-appointment-apis.sh
# ./test-appointment-apis.sh
#
# @author Kiro
# @since 2024-12-20

# 设置颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 服务器配置
BASE_URL="http://localhost:8081"
API_BASE="${BASE_URL}/api/v1"

# 测试计数器
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
    ((PASSED_TESTS++))
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
    ((FAILED_TESTS++))
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# 测试函数
test_api() {
    local test_name="$1"
    local method="$2"
    local url="$3"
    local data="$4"
    local expected_status="$5"
    local expected_success="$6"
    
    ((TOTAL_TESTS++))
    
    log_info "测试: $test_name"
    
    if [ "$method" = "POST" ]; then
        response=$(curl -s -w "\n%{http_code}" -X POST \
            -H "Content-Type: application/json" \
            -d "$data" \
            "$url")
    else
        response=$(curl -s -w "\n%{http_code}" -X GET "$url")
    fi
    
    # 分离响应体和状态码
    http_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    # 检查HTTP状态码
    if [ "$http_code" != "$expected_status" ]; then
        log_error "HTTP状态码错误: 期望 $expected_status, 实际 $http_code"
        echo "响应内容: $response_body"
        return 1
    fi
    
    # 检查响应格式
    success_value=$(echo "$response_body" | grep -o '"success":[^,}]*' | cut -d':' -f2 | tr -d ' ')
    
    if [ "$success_value" != "$expected_success" ]; then
        log_error "业务状态错误: 期望 success=$expected_success, 实际 success=$success_value"
        echo "响应内容: $response_body"
        return 1
    fi
    
    log_success "$test_name - 通过"
    echo "响应: $response_body" | head -c 200
    echo "..."
    echo ""
    return 0
}

# 开始测试
echo "========================================"
echo "蔓莎公主摄影小程序 - 预约管理系统API测试"
echo "========================================"
echo ""

# 检查服务器连接
log_info "检查服务器连接状态..."
health_response=$(curl -s "${BASE_URL}/actuator/health" 2>/dev/null)
if [ $? -eq 0 ]; then
    log_success "服务器连接正常"
else
    log_error "无法连接到服务器 $BASE_URL"
    log_warning "请确保后端服务已启动"
    exit 1
fi

echo ""

# 1. 测试预约创建 - 成功情况
log_info "=== 测试1: 预约创建功能 ==="

# 生成未来时间（明天14:00）
future_time=$(date -d "tomorrow 14:00" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || date -v+1d -v14H -v0M -v0S '+%Y-%m-%d %H:%M:%S')

create_appointment_data='{
    "serviceId": 1,
    "serviceType": "个人写真摄影",
    "appointmentTime": "'$future_time'",
    "duration": 60,
    "customerName": "张小姐",
    "customerPhone": "13812345678",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "notes": "希望拍摄清新风格的照片",
    "userId": 1,
    "shopId": 1
}'

test_api "创建预约 - 成功" "POST" "${API_BASE}/services/booking" "$create_appointment_data" "200" "true"

# 2. 测试预约创建 - 时间冲突
log_info "=== 测试2: 预约时间冲突检测 ==="

# 使用相同时间创建第二个预约
conflict_appointment_data='{
    "serviceId": 2,
    "serviceType": "情侣写真摄影",
    "appointmentTime": "'$future_time'",
    "duration": 90,
    "customerName": "李先生",
    "customerPhone": "13987654321",
    "peopleCount": 2,
    "totalAmount": 499.0,
    "notes": "情侣写真拍摄",
    "userId": 2,
    "shopId": 1
}'

test_api "创建预约 - 时间冲突" "POST" "${API_BASE}/services/booking" "$conflict_appointment_data" "200" "false"

# 3. 测试预约创建 - 过去时间
log_info "=== 测试3: 过去时间预约验证 ==="

# 生成过去时间
past_time=$(date -d "yesterday 10:00" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || date -v-1d -v10H -v0M -v0S '+%Y-%m-%d %H:%M:%S')

past_appointment_data='{
    "serviceId": 1,
    "serviceType": "个人写真摄影",
    "appointmentTime": "'$past_time'",
    "duration": 60,
    "customerName": "王女士",
    "customerPhone": "13555666777",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "notes": "测试过去时间",
    "userId": 3,
    "shopId": 1
}'

test_api "创建预约 - 过去时间" "POST" "${API_BASE}/services/booking" "$past_appointment_data" "400" "false"

# 4. 测试预约创建 - 参数验证
log_info "=== 测试4: 预约参数验证 ==="

# 缺少必填字段
invalid_appointment_data='{
    "serviceId": 1,
    "serviceType": "",
    "appointmentTime": "'$future_time'",
    "duration": 60,
    "customerName": "",
    "customerPhone": "invalid-phone",
    "peopleCount": 0,
    "totalAmount": -100.0
}'

test_api "创建预约 - 参数验证" "POST" "${API_BASE}/services/booking" "$invalid_appointment_data" "400" "false"

# 5. 测试用户预约查询
log_info "=== 测试5: 用户预约查询功能 ==="

test_api "查询用户预约 - 成功" "GET" "${API_BASE}/services/user/appointments?userId=1" "" "200" "true"

# 6. 测试用户预约查询 - 用户ID为空
test_api "查询用户预约 - 用户ID为空" "GET" "${API_BASE}/services/user/appointments" "" "200" "false"

# 7. 测试用户预约查询 - 不存在的用户
test_api "查询用户预约 - 不存在的用户" "GET" "${API_BASE}/services/user/appointments?userId=999" "" "200" "true"

# 8. 测试预约详情查询
log_info "=== 测试6: 预约详情查询功能 ==="

# 先创建一个预约获取预约号
future_time2=$(date -d "tomorrow 16:00" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || date -v+1d -v16H -v0M -v0S '+%Y-%m-%d %H:%M:%S')

detail_appointment_data='{
    "serviceId": 3,
    "serviceType": "商业摄影",
    "appointmentTime": "'$future_time2'",
    "duration": 120,
    "customerName": "赵总",
    "customerPhone": "13666777888",
    "peopleCount": 1,
    "totalAmount": 899.0,
    "notes": "商业形象照拍摄",
    "userId": 4,
    "shopId": 1
}'

# 创建预约并提取预约号
create_response=$(curl -s -X POST \
    -H "Content-Type: application/json" \
    -d "$detail_appointment_data" \
    "${API_BASE}/services/booking")

appointment_no=$(echo "$create_response" | grep -o '"appointmentNo":"[^"]*"' | cut -d'"' -f4)

if [ -n "$appointment_no" ]; then
    log_info "创建预约成功，预约号: $appointment_no"
    test_api "查询预约详情 - 成功" "GET" "${API_BASE}/appointments/$appointment_no" "" "200" "true"
else
    log_warning "无法提取预约号，跳过预约详情查询测试"
fi

# 9. 测试预约状态管理
log_info "=== 测试7: 预约状态管理功能 ==="

if [ -n "$appointment_no" ]; then
    # 测试状态更新（需要预约ID，这里使用1作为示例）
    test_api "更新预约状态 - 确认" "PUT" "${API_BASE}/appointments/1/status?status=CONFIRMED&notes=预约已确认" "" "200" "true"
    
    test_api "取消预约" "PUT" "${API_BASE}/appointments/1/cancel?reason=客户临时有事" "" "200" "true"
else
    log_warning "跳过预约状态管理测试（无有效预约ID）"
fi

# 10. 测试并发预约场景
log_info "=== 测试8: 并发预约处理 ==="

# 生成新的时间点
future_time3=$(date -d "tomorrow 18:00" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || date -v+1d -v18H -v0M -v0S '+%Y-%m-%d %H:%M:%S')

concurrent_appointment1='{
    "serviceId": 1,
    "serviceType": "个人写真摄影",
    "appointmentTime": "'$future_time3'",
    "duration": 60,
    "customerName": "并发测试1",
    "customerPhone": "13111111111",
    "peopleCount": 1,
    "totalAmount": 299.0,
    "userId": 101,
    "shopId": 1
}'

concurrent_appointment2='{
    "serviceId": 2,
    "serviceType": "情侣写真摄影",
    "appointmentTime": "'$future_time3'",
    "duration": 60,
    "customerName": "并发测试2",
    "customerPhone": "13222222222",
    "peopleCount": 2,
    "totalAmount": 499.0,
    "userId": 102,
    "shopId": 1
}'

# 并发发送请求
log_info "发送并发预约请求..."

curl -s -X POST \
    -H "Content-Type: application/json" \
    -d "$concurrent_appointment1" \
    "${API_BASE}/services/booking" > /tmp/concurrent1.json &

curl -s -X POST \
    -H "Content-Type: application/json" \
    -d "$concurrent_appointment2" \
    "${API_BASE}/services/booking" > /tmp/concurrent2.json &

# 等待请求完成
wait

# 检查并发结果
success1=$(grep -o '"success":[^,}]*' /tmp/concurrent1.json | cut -d':' -f2 | tr -d ' ')
success2=$(grep -o '"success":[^,}]*' /tmp/concurrent2.json | cut -d':' -f2 | tr -d ' ')

log_info "并发测试结果:"
log_info "请求1结果: success=$success1"
log_info "请求2结果: success=$success2"

# 至少有一个应该成功，一个应该失败（时间冲突）
if [ "$success1" = "true" ] && [ "$success2" = "false" ]; then
    log_success "并发预约处理 - 正确（请求1成功，请求2冲突）"
    ((PASSED_TESTS++))
elif [ "$success1" = "false" ] && [ "$success2" = "true" ]; then
    log_success "并发预约处理 - 正确（请求2成功，请求1冲突）"
    ((PASSED_TESTS++))
elif [ "$success1" = "true" ] && [ "$success2" = "true" ]; then
    log_error "并发预约处理 - 错误（两个请求都成功，未检测到冲突）"
    ((FAILED_TESTS++))
else
    log_error "并发预约处理 - 错误（两个请求都失败）"
    ((FAILED_TESTS++))
fi

((TOTAL_TESTS++))

# 清理临时文件
rm -f /tmp/concurrent1.json /tmp/concurrent2.json

# 11. 测试预约号生成格式
log_info "=== 测试9: 预约号生成格式验证 ==="

# 创建预约并验证预约号格式
future_time4=$(date -d "tomorrow 20:00" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || date -v+1d -v20H -v0M -v0S '+%Y-%m-%d %H:%M:%S')

format_test_data='{
    "serviceId": 1,
    "serviceType": "格式测试",
    "appointmentTime": "'$future_time4'",
    "duration": 60,
    "customerName": "格式测试",
    "customerPhone": "13999999999",
    "peopleCount": 1,
    "totalAmount": 100.0,
    "userId": 999,
    "shopId": 1
}'

format_response=$(curl -s -X POST \
    -H "Content-Type: application/json" \
    -d "$format_test_data" \
    "${API_BASE}/services/booking")

format_appointment_no=$(echo "$format_response" | grep -o '"appointmentNo":"[^"]*"' | cut -d'"' -f4)

if [ -n "$format_appointment_no" ]; then
    log_info "生成的预约号: $format_appointment_no"
    
    # 验证预约号格式: APT + 8位日期 + 6位随机数 = 17位
    if [[ "$format_appointment_no" =~ ^APT[0-9]{14}$ ]]; then
        log_success "预约号格式验证 - 通过（格式正确）"
        ((PASSED_TESTS++))
    else
        log_error "预约号格式验证 - 失败（格式不正确）"
        ((FAILED_TESTS++))
    fi
    ((TOTAL_TESTS++))
else
    log_error "预约号格式验证 - 失败（无法获取预约号）"
    ((FAILED_TESTS++))
    ((TOTAL_TESTS++))
fi

# 测试总结
echo ""
echo "========================================"
echo "测试总结"
echo "========================================"
echo "总测试数: $TOTAL_TESTS"
echo -e "通过测试: ${GREEN}$PASSED_TESTS${NC}"
echo -e "失败测试: ${RED}$FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}所有测试通过！预约管理系统功能正常。${NC}"
    exit 0
else
    echo -e "${RED}有 $FAILED_TESTS 个测试失败，请检查系统实现。${NC}"
    exit 1
fi