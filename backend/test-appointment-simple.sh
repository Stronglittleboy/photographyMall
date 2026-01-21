#!/bin/bash

# 蔓莎公主摄影小程序 - 预约管理系统API简单测试脚本
# 
# @author Kiro
# @since 2024-12-20

BASE_URL="http://localhost:8081"
API_BASE="$BASE_URL/api/v1"

echo "=========================================="
echo "蔓莎公主摄影小程序 - 预约管理系统API测试"
echo "=========================================="
echo ""

# 检查服务器连接
echo "1. 检查服务器连接状态..."
curl -s "$BASE_URL/actuator/health"
echo ""
echo ""

# 测试用户预约查询
echo "2. 测试用户预约查询..."
curl -s -X GET "$API_BASE/services/user/appointments?userId=999" -H "Content-Type: application/json"
echo ""
echo ""

# 测试预约创建 - 简化版本
echo "3. 测试预约创建..."
curl -s -X POST "$API_BASE/services/booking" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": 1,
    "serviceType": "测试服务",
    "appointmentTime": "2026-01-05 14:00:00",
    "duration": 60,
    "customerName": "测试用户",
    "customerPhone": "13999999999",
    "peopleCount": 1,
    "totalAmount": 100.0,
    "userId": 999,
    "notes": "API测试预约"
  }'
echo ""
echo ""

# 再次查询用户预约
echo "4. 再次查询用户预约..."
curl -s -X GET "$API_BASE/services/user/appointments?userId=999" -H "Content-Type: application/json"
echo ""
echo ""

echo "测试完成！"