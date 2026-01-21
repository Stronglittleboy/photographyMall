#!/bin/bash
# Photography Miniprogram API Testing Script
# 蔓莎公主摄影小程序API测试脚本

echo "🔍 开始测试蔓莎公主摄影小程序API..."

BASE_URL="http://localhost:8080"
RESULTS=()

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
NC='\033[0m' # No Color

# 测试函数
test_api() {
    local name="$1"
    local url="$2"
    local expected_field="$3"
    
    echo -e "\n${YELLOW}📍 测试${name}API...${NC}"
    
    response=$(curl -s -w "HTTPSTATUS:%{http_code}" "$url" 2>/dev/null)
    http_code=$(echo "$response" | tr -d '\n' | sed -e 's/.*HTTPSTATUS://')
    body=$(echo "$response" | sed -e 's/HTTPSTATUS\:.*//g')
    
    if [ "$http_code" -eq 200 ]; then
        if echo "$body" | grep -q '"success":true'; then
            echo -e "${GREEN}✅ ${name}API测试通过${NC}"
            if [ -n "$expected_field" ]; then
                count=$(echo "$body" | grep -o "$expected_field" | wc -l)
                echo -e "${CYAN}   数据项数量: $count${NC}"
            fi
            RESULTS+=("$name:PASS")
        else
            echo -e "${RED}❌ ${name}API返回失败${NC}"
            RESULTS+=("$name:FAIL")
        fi
    else
        echo -e "${RED}❌ ${name}API请求失败 (HTTP $http_code)${NC}"
        RESULTS+=("$name:ERROR")
    fi
}

# Test 1: Shop Info API
test_api "店铺信息" "$BASE_URL/api/v1/shop/info" "name"

# Test 2: Services - Discounts
test_api "优惠信息" "$BASE_URL/api/v1/services/discounts" "title"

# Test 3: Services - Categories
test_api "服务分类" "$BASE_URL/api/v1/services/categories" "name"

# Test 4: Services - Booking
test_api "预约服务" "$BASE_URL/api/v1/services/booking" "name"

# Test 5: Health Check
echo -e "\n${YELLOW}🏥 测试应用健康检查...${NC}"
health_response=$(curl -s "$BASE_URL/actuator/health" 2>/dev/null)
if echo "$health_response" | grep -q '"status":"UP"'; then
    echo -e "${GREEN}✅ 应用健康检查通过${NC}"
    RESULTS+=("健康检查:PASS")
else
    echo -e "${RED}❌ 应用健康检查失败${NC}"
    RESULTS+=("健康检查:FAIL")
fi

# Test 6: File Management (optional)
test_api "文件管理" "$BASE_URL/api/v1/files/list?category=banner" "url"

# Summary
echo -e "\n${MAGENTA}📊 测试结果汇总:${NC}"
echo "=================================================="

pass_count=0
fail_count=0
error_count=0

for result in "${RESULTS[@]}"; do
    name=$(echo "$result" | cut -d':' -f1)
    status=$(echo "$result" | cut -d':' -f2)
    
    case $status in
        "PASS")
            echo -e "${GREEN}[PASS] $name${NC}"
            ((pass_count++))
            ;;
        "FAIL")
            echo -e "${RED}[FAIL] $name${NC}"
            ((fail_count++))
            ;;
        "ERROR")
            echo -e "${RED}[ERROR] $name${NC}"
            ((error_count++))
            ;;
    esac
done

total_tests=${#RESULTS[@]}
echo -e "\n总计: $total_tests 个测试"
echo -e "${GREEN}通过: $pass_count${NC}"
echo -e "${RED}失败: $fail_count${NC}"
echo -e "${RED}错误: $error_count${NC}"

if [ $fail_count -eq 0 ] && [ $error_count -eq 0 ]; then
    echo -e "\n${GREEN}🎉 所有API测试通过！系统运行正常。${NC}"
else
    echo -e "\n${YELLOW}⚠️  发现问题，请检查失败的API接口。${NC}"
fi

echo -e "\n${CYAN}💡 提示: 可以导入 postman-collection.json 到Postman进行更详细的测试${NC}"