#!/bin/bash

# 蔓莎公主摄影小程序 - 时间冲突检测测试脚本

echo "=== 时间冲突检测测试 ==="
echo "测试时间: $(date)"
echo "服务器: http://localhost:8080"
echo ""

# 测试数据
BASE_URL="http://localhost:8080"
APPOINTMENT_URL="$BASE_URL/api/v1/services/booking"

# 第一个预约 - 应该成功
echo "1. 创建第一个预约 (2026-01-04 14:00-15:00)"
echo "----------------------------------------"
RESPONSE1=$(curl -s -X POST "$APPOINTMENT_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": 1,
    "serviceType": "写真拍摄",
    "appointmentTime": "2026-01-04 14:00:00",
    "duration": 60,
    "customerName": "张三",
    "customerPhone": "13800138001",
    "notes": "第一个测试预约",
    "totalAmount": 200.00,
    "peopleCount": 2
  }')

echo "响应: $RESPONSE1"
echo ""

# 第二个预约 - 时间重叠，应该失败
echo "2. 创建重叠预约 (2026-01-04 14:30-15:30) - 应该检测到冲突"
echo "--------------------------------------------------------"
RESPONSE2=$(curl -s -X POST "$APPOINTMENT_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": 1,
    "serviceType": "个人写真",
    "appointmentTime": "2026-01-04 14:30:00",
    "duration": 60,
    "customerName": "李四",
    "customerPhone": "13800138002",
    "notes": "测试时间冲突",
    "totalAmount": 300.00,
    "peopleCount": 1
  }')

echo "响应: $RESPONSE2"
echo ""

# 第三个预约 - 不重叠，应该成功
echo "3. 创建不重叠预约 (2026-01-04 16:00-17:00) - 应该成功"
echo "----------------------------------------------------"
RESPONSE3=$(curl -s -X POST "$APPOINTMENT_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": 2,
    "serviceType": "证件照",
    "appointmentTime": "2026-01-04 16:00:00",
    "duration": 60,
    "customerName": "王五",
    "customerPhone": "13800138003",
    "notes": "不冲突的预约",
    "totalAmount": 100.00,
    "peopleCount": 1
  }')

echo "响应: $RESPONSE3"
echo ""

# 分析结果
echo "=== 测试结果分析 ==="
echo "预期结果:"
echo "- 第一个预约: 成功创建"
echo "- 第二个预约: 失败 (时间冲突)"
echo "- 第三个预约: 成功创建"
echo ""

# 检查响应中的关键字
if echo "$RESPONSE1" | grep -q '"success":true'; then
    echo "✅ 第一个预约: 成功"
else
    echo "❌ 第一个预约: 失败"
fi

if echo "$RESPONSE2" | grep -q "时间段已被预约\|时间冲突"; then
    echo "✅ 第二个预约: 正确检测到时间冲突"
elif echo "$RESPONSE2" | grep -q '"success":false'; then
    echo "⚠️  第二个预约: 失败 (可能是其他原因)"
else
    echo "❌ 第二个预约: 意外成功 (时间冲突检测失效)"
fi

if echo "$RESPONSE3" | grep -q '"success":true'; then
    echo "✅ 第三个预约: 成功"
else
    echo "❌ 第三个预约: 失败"
fi

echo ""
echo "=== 测试完成 ==="