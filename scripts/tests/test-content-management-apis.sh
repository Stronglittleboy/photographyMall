#!/bin/bash

# 测试内容管理API接口
# 测试服务分类、服务项目、优惠活动的API连接

echo "=== 蔓莎公主摄影小程序 - 内容管理API测试 ==="
echo "测试时间: $(date)"
echo ""

# 后端服务地址
BASE_URL="http://localhost:8080/api/v1"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 测试函数
test_api() {
    local method=$1
    local url=$2
    local description=$3
    local data=$4
    
    echo -e "${YELLOW}测试: ${description}${NC}"
    echo "请求: $method $url"
    
    if [ -n "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X $method \
            -H "Content-Type: application/json" \
            -d "$data" \
            "$BASE_URL$url")
    else
        response=$(curl -s -w "\n%{http_code}" -X $method \
            -H "Content-Type: application/json" \
            "$BASE_URL$url")
    fi
    
    # 分离响应体和状态码
    http_code=$(echo "$response" | tail -n1)
    response_body=$(echo "$response" | head -n -1)
    
    if [ "$http_code" -eq 200 ]; then
        echo -e "${GREEN}✓ 成功 (HTTP $http_code)${NC}"
        echo "响应: $(echo "$response_body" | jq -r '.message // .data // .' 2>/dev/null || echo "$response_body")"
    else
        echo -e "${RED}✗ 失败 (HTTP $http_code)${NC}"
        echo "响应: $response_body"
    fi
    echo ""
}

echo "=== 1. 服务分类API测试 ==="

# 获取服务分类
test_api "GET" "/services/categories" "获取服务分类列表"

# 创建单个服务分类（测试管理员接口）
category_data='{
  "name": "婚纱摄影",
  "description": "专业婚纱照拍摄服务",
  "icon": "👰",
  "sortOrder": 1,
  "isActive": true
}'

test_api "POST" "/services/admin/categories" "创建服务分类" "$category_data"

echo "=== 2. 服务项目API测试 ==="

# 获取服务项目（使用预约服务接口）
test_api "GET" "/services/booking" "获取服务项目列表"

# 获取服务详情
test_api "GET" "/services/booking/1" "获取服务详情"

echo "=== 3. 优惠活动API测试 ==="

# 获取优惠活动
test_api "GET" "/services/discounts" "获取优惠活动列表"

# 创建优惠活动（测试管理员接口）
discount_data='{
  "title": "新客专享优惠",
  "description": "首次拍摄立享优惠，仅限新客户",
  "discountType": "FIXED_AMOUNT",
  "discountValue": 200,
  "minAmount": 0,
  "maxUsage": 100,
  "validFrom": "2025-01-01T00:00:00",
  "validTo": "2025-12-31T23:59:59",
  "isActive": true
}'

test_api "POST" "/services/admin/discounts" "创建优惠活动" "$discount_data"

echo "=== 4. 健康检查 ==="

# 健康检查
test_api "GET" "/actuator/health" "后端服务健康检查"

echo "=== 5. 店铺信息测试 ==="

# 店铺信息
test_api "GET" "/shop/info" "获取店铺信息"

echo "=== 测试完成 ==="
echo "如果看到大部分API返回成功，说明前后端API连接正常"
echo "如果有失败的API，请检查："
echo "1. 后端服务是否正常运行 (http://localhost:8080)"
echo "2. 数据库连接是否正常"
echo "3. 相关Controller是否正确配置路径"
echo ""
echo "注意事项："
echo "- 服务分类和优惠活动的批量更新需要使用单个创建接口"
echo "- 服务项目的管理功能可能需要后端进一步开发"
echo "- 管理员接口可能需要认证，当前测试暂时跳过认证"
echo ""