#!/bin/bash

# 简单的订单API测试脚本
BASE_URL="http://localhost:8080/api/v1"

echo "=== 订单管理API简单测试 ==="
echo "测试时间: $(date)"
echo ""

# 等待服务启动
echo "等待服务启动..."
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo "服务已启动"
        break
    fi
    echo "等待中... ($i/30)"
    sleep 2
done

# 测试健康检查
echo ""
echo "1. 测试健康检查"
curl -s http://localhost:8080/actuator/health | jq '.' || echo "健康检查失败"

# 测试创建订单
echo ""
echo "2. 测试创建订单"
curl -s -X POST "$BASE_URL/orders" \
  -H "Content-Type: application/json" \
  -d '{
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
  }' | jq '.' || echo "创建订单失败"

# 测试获取用户订单列表
echo ""
echo "3. 测试获取用户订单列表"
curl -s "$BASE_URL/user/1/orders" | jq '.' || echo "获取用户订单列表失败"

# 测试管理端分页查询订单
echo ""
echo "4. 测试管理端分页查询订单"
curl -s "$BASE_URL/admin/orders?page=1&size=10" | jq '.' || echo "分页查询订单失败"

# 测试获取订单统计
echo ""
echo "5. 测试获取订单统计"
curl -s "$BASE_URL/admin/orders/stats" | jq '.' || echo "获取订单统计失败"

echo ""
echo "测试完成"