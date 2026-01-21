#!/bin/bash

# 蔓莎公主摄影小程序API测试脚本
echo "=== 蔓莎公主摄影小程序API测试 ==="
echo "测试时间: $(date)"
echo ""

BASE_URL="http://localhost:8080"

# 测试健康检查
echo "1. 测试健康检查..."
curl -s -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" \
  "$BASE_URL/actuator/health" | head -1
echo ""

# 测试店铺信息
echo "2. 测试获取店铺信息..."
curl -s -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" \
  -H "Content-Type: application/json" \
  "$BASE_URL/api/v1/shop/info" | head -1
echo ""

# 测试优惠信息
echo "3. 测试获取优惠信息..."
curl -s -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" \
  "$BASE_URL/api/v1/services/discounts" | head -1
echo ""

# 测试服务分类
echo "4. 测试获取服务分类..."
curl -s -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" \
  "$BASE_URL/api/v1/services/categories" | head -1
echo ""

# 测试预约服务
echo "5. 测试获取预约服务..."
curl -s -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" \
  "$BASE_URL/api/v1/services/booking" | head -1
echo ""

# 测试文件列表
echo "6. 测试获取图片列表..."
curl -s -w "状态码: %{http_code}, 响应时间: %{time_total}s\n" \
  "$BASE_URL/api/v1/files/list?category=banner" | head -1
echo ""

echo "=== API测试完成 ==="