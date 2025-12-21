#!/bin/bash

# 店铺信息API测试脚本
# 用于验证ShopController的基本功能

BASE_URL="http://localhost:8080/api/v1/shop"

echo "=== 蔓莎公主摄影小程序 - 店铺API测试 ==="
echo "测试时间: $(date)"
echo "基础URL: $BASE_URL"
echo ""

# 测试1: 获取店铺信息
echo "1. 测试获取店铺信息 (GET /api/v1/shop/info)"
echo "-------------------------------------------"
curl -X GET "$BASE_URL/info" \
  -H "Content-Type: application/json" \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

# 测试2: 更新店铺信息
echo "2. 测试更新店铺信息 (PUT /api/v1/shop/info)"
echo "-------------------------------------------"
curl -X PUT "$BASE_URL/info" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "蔓莎公主摄影工作室",
    "address": "北京市朝阳区XX路XX号",
    "businessHours": "09:00-21:00",
    "notice": "欢迎光临！本月证件照8折优惠！",
    "latitude": 39.9042,
    "longitude": 116.4074,
    "guide": "地铁1号线XX站A出口步行5分钟",
    "parking": "门口免费停车位10个",
    "tags": ["写真", "证件照", "全家福"],
    "images": [
      "https://example.com/image1.jpg",
      "https://example.com/image2.jpg"
    ]
  }' \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

# 测试3: 添加轮播图片
echo "3. 测试添加轮播图片 (POST /api/v1/shop/images)"
echo "---------------------------------------------"
curl -X POST "$BASE_URL/images" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "imageUrl=https://example.com/new-image.jpg" \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

# 测试4: 更新店铺公告
echo "4. 测试更新店铺公告 (PUT /api/v1/shop/notice)"
echo "--------------------------------------------"
curl -X PUT "$BASE_URL/notice" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "notice=最新公告：本月证件照8折优惠，全家福买二送一！" \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

# 测试5: 删除轮播图片
echo "5. 测试删除轮播图片 (DELETE /api/v1/shop/images)"
echo "-----------------------------------------------"
curl -X DELETE "$BASE_URL/images" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "imageUrl=https://example.com/image1.jpg" \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

# 测试6: 参数验证测试 - 无效的营业时间格式
echo "6. 测试参数验证 - 无效营业时间格式"
echo "--------------------------------"
curl -X PUT "$BASE_URL/info" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试店铺",
    "businessHours": "9:00-21:00"
  }' \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

# 测试7: 参数验证测试 - 无效的地理坐标
echo "7. 测试参数验证 - 无效地理坐标"
echo "-----------------------------"
curl -X PUT "$BASE_URL/info" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试店铺",
    "latitude": 91.0,
    "longitude": 181.0
  }' \
  -w "\n状态码: %{http_code}\n响应时间: %{time_total}s\n" \
  -s | jq '.' 2>/dev/null || echo "响应不是有效的JSON格式"
echo ""

echo "=== 测试完成 ==="
echo "注意: 如果看到连接错误，请确保后端服务已启动在 http://localhost:8080"
echo "启动命令: cd backend && mvn spring-boot:run"